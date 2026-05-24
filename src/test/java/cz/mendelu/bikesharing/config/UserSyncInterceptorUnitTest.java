package cz.mendelu.bikesharing.config;

import cz.mendelu.bikesharing.domain.user.BikeUserService;
import cz.mendelu.bikesharing.utils.exceptions.RateLimitException;
import io.github.bucket4j.Bucket;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

public class UserSyncInterceptorUnitTest {

    @AfterEach
    public void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    public void testPreHandle_WithJwtSyncsUserAndConsumesBucket() throws Exception {
        // given
        Jwt jwt = jwt("kc-1");
        Principal principal = new Principal(
                "kc-1",
                "user",
                "user@mail.com",
                "Test User",
                "Test",
                "User",
                List.of("USER"),
                PricingPlan.BASIC
        );
        PrincipalFactory principalFactory = mock(PrincipalFactory.class);
        BikeUserService bikeUserService = mock(BikeUserService.class);
        RateLimitingService rateLimitingService = mock(RateLimitingService.class);
        Bucket bucket = mock(Bucket.class);
        when(principalFactory.of(jwt)).thenReturn(principal);
        when(rateLimitingService.resolveBucket(jwt)).thenReturn(bucket);
        when(bucket.tryConsume(1)).thenReturn(true);
        setAuthenticationPrincipal(jwt);

        UserSyncInterceptor interceptor = new UserSyncInterceptor(
                principalFactory,
                bikeUserService,
                rateLimitingService
        );

        // when
        boolean result = interceptor.preHandle(request(), mock(HttpServletResponse.class), new Object());

        // then
        assertThat(result, is(true));
        verify(bikeUserService).syncUser(principal);
        verify(bucket).tryConsume(1);
    }

    @Test
    public void testPreHandle_AnonymousDoesNotSyncUser() throws Exception {
        // given
        PrincipalFactory principalFactory = mock(PrincipalFactory.class);
        BikeUserService bikeUserService = mock(BikeUserService.class);
        RateLimitingService rateLimitingService = mock(RateLimitingService.class);
        Bucket bucket = mock(Bucket.class);
        when(rateLimitingService.resolveBucket(null)).thenReturn(bucket);
        when(bucket.tryConsume(1)).thenReturn(true);

        UserSyncInterceptor interceptor = new UserSyncInterceptor(
                principalFactory,
                bikeUserService,
                rateLimitingService
        );

        // when
        boolean result = interceptor.preHandle(request(), mock(HttpServletResponse.class), new Object());

        // then
        assertThat(result, is(true));
        verifyNoInteractions(bikeUserService);
        verify(rateLimitingService).resolveBucket(null);
    }

    @Test
    public void testPreHandle_WhenBucketIsEmptyThrowsRateLimitException() {
        // given
        RateLimitingService rateLimitingService = mock(RateLimitingService.class);
        Bucket bucket = mock(Bucket.class);
        when(rateLimitingService.resolveBucket(null)).thenReturn(bucket);
        when(bucket.tryConsume(1)).thenReturn(false);

        UserSyncInterceptor interceptor = new UserSyncInterceptor(
                mock(PrincipalFactory.class),
                mock(BikeUserService.class),
                rateLimitingService
        );

        // when + then
        assertThrows(
                RateLimitException.class,
                () -> interceptor.preHandle(request(), mock(HttpServletResponse.class), new Object())
        );
    }

    private void setAuthenticationPrincipal(Jwt jwt) {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(jwt);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    private HttpServletRequest request() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getMethod()).thenReturn("GET");
        when(request.getRequestURI()).thenReturn("/api/rides");
        return request;
    }

    private Jwt jwt(String subject) {
        return new Jwt(
                "token",
                Instant.now(),
                Instant.now().plusSeconds(60),
                java.util.Map.of("alg", "none"),
                java.util.Map.of("sub", subject)
        );
    }
}
