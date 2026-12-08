package vn.restauranthub.common.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.util.Collection;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;
import vn.restauranthub.common.config.JwtProperties;
import vn.restauranthub.common.error.BusinessException;
import vn.restauranthub.common.error.ErrorCode;

@Service
public class JwtTokenService {

    private final SecretKey signingKey;
    private final JwtProperties jwtProperties;
    private final Clock clock;

    public JwtTokenService(JwtProperties jwtProperties, Clock clock) {
        this.jwtProperties = jwtProperties;
        this.clock = clock;
        this.signingKey = Keys.hmacShaKeyFor(jwtProperties.secret().getBytes(StandardCharsets.UTF_8));
    }

    public String generateAccessToken(Long userId, String username, Set<Role> roles) {
        Instant now = clock.instant();
        Instant expiresAt = now.plus(jwtProperties.accessTtl());
        List<String> roleNames = roles.stream().map(Enum::name).toList();

        return Jwts.builder()
                .subject(username)
                .claim("uid", userId)
                .claim("roles", roleNames)
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiresAt))
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    public AuthenticatedUser parseAccessToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .verifyWith(signingKey)
                    .clock(() -> Date.from(clock.instant()))
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();

            String username = claims.getSubject();
            Number uidNumber = claims.get("uid", Number.class);
            if (username == null || uidNumber == null) {
                throw new BusinessException(ErrorCode.TOKEN_EXPIRED, "Invalid access token claims");
            }

            Set<Role> roles = new LinkedHashSet<>();
            Object rawRoles = claims.get("roles");
            if (rawRoles instanceof Collection<?> collection) {
                for (Object item : collection) {
                    roles.add(Role.valueOf(String.valueOf(item)));
                }
            }
            return new AuthenticatedUser(uidNumber.longValue(), username, Set.copyOf(roles));
        } catch (JwtException | IllegalArgumentException ex) {
            throw new BusinessException(ErrorCode.TOKEN_EXPIRED, "Access token is invalid or expired");
        }
    }

    public long accessTokenTtlSeconds() {
        return jwtProperties.accessTtl().toSeconds();
    }
}
