package vn.restauranthub.common.error;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;
import org.springframework.mock.web.MockHttpServletRequest;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler(
            Clock.fixed(Instant.parse("2026-12-08T01:00:00Z"), ZoneOffset.UTC));

    @Test
    void businessExceptionProducesRfc7807ProblemDetailWithErrorCode() {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/login");
        BusinessException ex = new BusinessException(ErrorCode.INVALID_CREDENTIALS, "Invalid username or password");

        ProblemDetail problem = handler.handleBusinessException(ex, request);

        assertThat(problem.getStatus()).isEqualTo(401);
        assertThat(problem.getTitle()).isEqualTo("Invalid credentials");
        assertThat(problem.getDetail()).isEqualTo("Invalid username or password");
        assertThat(problem.getInstance().toString()).isEqualTo("/api/auth/login");
        assertThat(problem.getProperties())
                .containsEntry("errorCode", "INVALID_CREDENTIALS")
                .containsEntry("timestamp", "2026-12-08T01:00:00Z");
    }

    @Test
    void unexpectedExceptionNeverExposesInternalDetailsOrStackTrace() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/orders");
        RuntimeException ex = new RuntimeException("Sensitive SQL syntax error detail");

        ProblemDetail problem = handler.handleUnexpected(ex, request);

        assertThat(problem.getStatus()).isEqualTo(500);
        assertThat(problem.getDetail()).isEqualTo("An unexpected internal error occurred");
        assertThat(problem.getDetail()).doesNotContain("SQL");
        assertThat(problem.getProperties())
                .containsEntry("errorCode", "INTERNAL_ERROR")
                .doesNotContainKey("trace");
    }
}
