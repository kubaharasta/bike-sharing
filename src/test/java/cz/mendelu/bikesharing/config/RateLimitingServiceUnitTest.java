package cz.mendelu.bikesharing.config;

import io.github.bucket4j.Bucket;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class RateLimitingServiceUnitTest {

    @Test
    public void testResolveBucket_AnonymousUsesFreeBucket() {
        // given
        RateLimitingService service = new RateLimitingService(mock(PrincipalFactory.class));
        ReflectionTestUtils.setField(service, "freeRateLimit", 2);
        service.init();

        // when
        Bucket bucket = service.resolveBucket(null);

        // then
        assertThat(bucket.tryConsume(1), is(true));
        assertThat(bucket.tryConsume(1), is(true));
        assertThat(bucket.tryConsume(1), is(false));
    }

    @Test
    public void testResolveBucket_AuthenticatedUserUsesPrincipalRateLimitAndSameBucket() {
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
        when(principalFactory.of(jwt)).thenReturn(principal);

        RateLimitingService service = new RateLimitingService(principalFactory);
        ReflectionTestUtils.setField(service, "freeRateLimit", 1);
        service.init();

        // when
        Bucket firstBucket = service.resolveBucket(jwt);
        Bucket secondBucket = service.resolveBucket(jwt);

        // then
        assertThat(firstBucket == secondBucket, is(true));
        assertThat(firstBucket.tryConsume(10), is(true));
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
