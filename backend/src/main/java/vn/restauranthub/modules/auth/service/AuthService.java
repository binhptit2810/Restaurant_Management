package vn.restauranthub.modules.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.restauranthub.common.config.FeatureFlagsProperties;
import vn.restauranthub.common.config.JwtProperties;
import vn.restauranthub.common.error.BusinessException;
import vn.restauranthub.common.error.ErrorCode;
import vn.restauranthub.common.ratelimit.RateLimiter;
import vn.restauranthub.common.security.JwtTokenService;
import vn.restauranthub.common.security.Role;
import vn.restauranthub.modules.auth.api.AuthTokenResponse;
import vn.restauranthub.modules.auth.api.LoginRequest;
import vn.restauranthub.modules.auth.api.RegisterRequest;
import vn.restauranthub.modules.auth.api.UserProfileResponse;
import vn.restauranthub.modules.auth.domain.RefreshTokenEntity;
import vn.restauranthub.modules.auth.repository.RefreshTokenRepository;
import vn.restauranthub.modules.user.api.CreateUserCommand;
import vn.restauranthub.modules.user.api.UserAccountFacade;
import vn.restauranthub.modules.user.api.UserAuthView;

@Service
public class AuthService {

    private static final int MAX_LOGIN_ATTEMPTS = 5;
    private static final Duration LOGIN_WINDOW = Duration.ofMinutes(5);
    private static final int REFRESH_TOKEN_BYTES = 32; // 256 bits

    private final SecureRandom secureRandom = new SecureRandom();
    private final UserAccountFacade userAccountFacade;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService jwtTokenService;
    private final JwtProperties jwtProperties;
    private final RateLimiter rateLimiter;
    private final FeatureFlagsProperties featureFlags;
    private final Clock clock;

    public AuthService(
            UserAccountFacade userAccountFacade,
            RefreshTokenRepository refreshTokenRepository,
            PasswordEncoder passwordEncoder,
            JwtTokenService jwtTokenService,
            JwtProperties jwtProperties,
            RateLimiter rateLimiter,
            FeatureFlagsProperties featureFlags,
            Clock clock) {
        this.userAccountFacade = userAccountFacade;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenService = jwtTokenService;
        this.jwtProperties = jwtProperties;
        this.rateLimiter = rateLimiter;
        this.featureFlags = featureFlags;
        this.clock = clock;
    }

    @Transactional
    public UserProfileResponse register(RegisterRequest request) {
        String normalizedUsername = request.username().trim();
        UserAuthView created = userAccountFacade.createUser(new CreateUserCommand(
                normalizedUsername,
                passwordEncoder.encode(request.password()),
                request.fullName().trim(),
                request.phone() == null ? null : request.phone().trim(),
                request.email() == null ? null : request.email().trim(),
                Set.of(Role.CUSTOMER)
        ));
        return toProfile(created);
    }

    @Transactional
    public IssuedAuthTokens login(LoginRequest request, String clientIp) {
        String normalizedUsername = request.username().trim();
        String rateLimitKey = loginRateLimitKey(normalizedUsername, clientIp);

        if (featureFlags.jwtRateLimit()
                && !rateLimiter.isAllowed(rateLimitKey, MAX_LOGIN_ATTEMPTS, LOGIN_WINDOW)) {
            throw new BusinessException(
                    ErrorCode.RATE_LIMITED,
                    "Too many failed login attempts. Please try again in 5 minutes.");
        }

        UserAuthView user = userAccountFacade.findByUsername(normalizedUsername)
                .filter(UserAuthView::active)
                .filter(u -> passwordEncoder.matches(request.password(), u.passwordHash()))
                .orElse(null);

        if (user == null) {
            if (featureFlags.jwtRateLimit()) {
                rateLimiter.recordFailure(rateLimitKey, LOGIN_WINDOW);
            }
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS, "Invalid username or password");
        }

        if (featureFlags.jwtRateLimit()) {
            rateLimiter.reset(rateLimitKey);
        }

        if (request.expectedRole() != null && !user.roles().contains(request.expectedRole())) {
            throw new BusinessException(
                    ErrorCode.ACCESS_DENIED,
                    "This account does not have the " + request.expectedRole().name()
                            + " role required for this login portal");
        }

        return issueTokens(user);
    }

    @Transactional
    public IssuedAuthTokens refresh(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED, "Refresh token is missing");
        }

        Instant now = clock.instant();
        String tokenHash = sha256Hex(rawRefreshToken);
        RefreshTokenEntity existing = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.TOKEN_EXPIRED, "Refresh token is invalid or expired"));

        if (existing.getRevokedAt() != null || !existing.getExpiresAt().isAfter(now)) {
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED, "Refresh token is revoked or expired");
        }

        UserAuthView user = userAccountFacade.findById(existing.getUserId())
                .filter(UserAuthView::active)
                .orElseThrow(() -> new BusinessException(
                        ErrorCode.TOKEN_EXPIRED, "User account is no longer active"));

        String newRawRefreshToken = generateRawRefreshToken();
        String newTokenHash = sha256Hex(newRawRefreshToken);

        existing.setRevokedAt(now);
        existing.setReplacedByTokenHash(newTokenHash);
        refreshTokenRepository.save(existing);

        saveRefreshToken(user.id(), newTokenHash, now);

        String accessToken = jwtTokenService.generateAccessToken(user.id(), user.username(), user.roles());
        AuthTokenResponse response = new AuthTokenResponse(
                accessToken, "Bearer", jwtTokenService.accessTokenTtlSeconds(), toProfile(user));
        return new IssuedAuthTokens(response, newRawRefreshToken);
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            return;
        }
        String tokenHash = sha256Hex(rawRefreshToken);
        refreshTokenRepository.findByTokenHash(tokenHash).ifPresent(entity -> {
            if (entity.getRevokedAt() == null) {
                entity.setRevokedAt(clock.instant());
                refreshTokenRepository.save(entity);
            }
        });
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(Long userId) {
        UserAuthView user = userAccountFacade.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.RESOURCE_NOT_FOUND, "User not found"));
        return toProfile(user);
    }

    private IssuedAuthTokens issueTokens(UserAuthView user) {
        Instant now = clock.instant();
        String rawRefreshToken = generateRawRefreshToken();
        saveRefreshToken(user.id(), sha256Hex(rawRefreshToken), now);

        String accessToken = jwtTokenService.generateAccessToken(user.id(), user.username(), user.roles());
        AuthTokenResponse response = new AuthTokenResponse(
                accessToken, "Bearer", jwtTokenService.accessTokenTtlSeconds(), toProfile(user));
        return new IssuedAuthTokens(response, rawRefreshToken);
    }

    private void saveRefreshToken(Long userId, String tokenHash, Instant now) {
        RefreshTokenEntity entity = new RefreshTokenEntity();
        entity.setUserId(userId);
        entity.setTokenHash(tokenHash);
        entity.setExpiresAt(now.plus(jwtProperties.refreshTtl()));
        refreshTokenRepository.save(entity);
    }

    private String generateRawRefreshToken() {
        byte[] bytes = new byte[REFRESH_TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 algorithm unavailable", ex);
        }
    }

    private String loginRateLimitKey(String username, String clientIp) {
        String safeIp = (clientIp == null || clientIp.isBlank()) ? "unknown" : clientIp.trim();
        return "login:" + username.toLowerCase(Locale.ROOT) + ":" + safeIp;
    }

    private UserProfileResponse toProfile(UserAuthView user) {
        List<String> sortedRoles = user.roles().stream()
                .map(Enum::name)
                .sorted()
                .toList();
        return new UserProfileResponse(
                user.id(),
                user.username(),
                user.fullName(),
                user.phone(),
                user.email(),
                sortedRoles
        );
    }

    public record IssuedAuthTokens(AuthTokenResponse body, String refreshToken) {
    }
}
