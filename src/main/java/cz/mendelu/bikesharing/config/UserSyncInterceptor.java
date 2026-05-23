package cz.mendelu.bikesharing.config;

import cz.mendelu.bikesharing.domain.user.BikeUserService;
import cz.mendelu.bikesharing.utils.exceptions.RateLimitException;
import io.github.bucket4j.Bucket;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
@Slf4j
public class UserSyncInterceptor implements HandlerInterceptor {

    private final PrincipalFactory principalFactory;
    private final BikeUserService bikeUserService;
    private final RateLimitingService rateLimitingService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        log.info("UserSyncInterceptor processing request: {} {}", request.getMethod(), request.getRequestURI());

        Jwt jwt = null;

        if (authentication != null && authentication.getPrincipal() instanceof Jwt parsedJwt) {
            jwt = parsedJwt;
        }

        if (jwt != null) {
            try {
                log.info("Principal is JWT. Subject: {}", jwt.getSubject());
                Principal principal = principalFactory.of(jwt);
                if (principal != null && principal.getId() != null) {
                    bikeUserService.syncUser(principal);
                }
            } catch (Exception e) {
                log.error("Failed to sync user from JWT token: {}", e.getMessage());
            }
        } else {
            log.info("No JWT token found in request (Anonymous user).");
        }

        Bucket bucket = rateLimitingService.resolveBucket(jwt);
        if (!bucket.tryConsume(1)) {
            log.warn("Rate limit exceeded for request: {} {}", request.getMethod(), request.getRequestURI());
            throw new RateLimitException();
        }

        return true;
    }
}
