package vn.restauranthub.common.websocket;

import org.springframework.http.HttpHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessagingException;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Component;
import vn.restauranthub.common.error.BusinessException;
import vn.restauranthub.common.security.AuthenticatedUser;
import vn.restauranthub.common.security.JwtTokenService;

@Component
public class StompJwtChannelInterceptor implements ChannelInterceptor {

    private static final String BEARER_PREFIX = "Bearer ";

    private final JwtTokenService jwtTokenService;

    public StompJwtChannelInterceptor(JwtTokenService jwtTokenService) {
        this.jwtTokenService = jwtTokenService;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            String authHeader = accessor.getFirstNativeHeader(HttpHeaders.AUTHORIZATION);
            if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
                throw new MessagingException("Missing or invalid Authorization header in STOMP CONNECT");
            }
            String token = authHeader.substring(BEARER_PREFIX.length()).trim();
            try {
                AuthenticatedUser user = jwtTokenService.parseAccessToken(token);
                UsernamePasswordAuthenticationToken principal =
                        new UsernamePasswordAuthenticationToken(user, null, user.authorities());
                accessor.setUser(principal);
            } catch (BusinessException ex) {
                throw new MessagingException("Invalid or expired JWT in STOMP CONNECT", ex);
            }
        }
        return message;
    }
}
