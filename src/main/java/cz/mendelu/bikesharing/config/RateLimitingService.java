package cz.mendelu.bikesharing.config;

import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class RateLimitingService {

    @Value("${app.rate-limit.free:10}")
    private int freeRateLimit;

    private PrincipalFactory principalFactory;

    private Bucket freeBucket;
    private final Map<String, Bucket> userBuckets = new ConcurrentHashMap<>();

    public RateLimitingService(PrincipalFactory principalFactory) {
        this.principalFactory = principalFactory;
    }

    @PostConstruct
    public void init() {
        this.freeBucket = createBucket(freeRateLimit);
    }

    public Bucket resolveBucket(Jwt jwt) {
        if (jwt == null) {
            return freeBucket;
        }

        Principal principal = principalFactory.of(jwt);

        return userBuckets.computeIfAbsent(
                principal.getId(),
                p -> createBucket(principal.getPricingPlan().getRateLimit())
        );
    }

    private Bucket createBucket(int rateLimit) {
        var limit = Bandwidth.classic(
                rateLimit,
                Refill.intervally(rateLimit, Duration.ofSeconds(60))
        );
        return Bucket.builder()
                .addLimit(limit)
                .build();
    }
}
