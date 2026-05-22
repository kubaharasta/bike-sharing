package cz.mendelu.bikesharing.config;

import cz.mendelu.bikesharing.domain.user.BikeUserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        log.info("UserSyncInterceptor processing request: {} {}", request.getMethod(), request.getRequestURI());
        
        if (authentication == null) {
            log.info("Authentication is NULL in SecurityContext.");
            return true;
        }


        if (authentication.getPrincipal() instanceof Jwt jwt) {
            log.info("Principal is JWT. Subject: {}", jwt.getSubject());
            Principal principal = principalFactory.of(jwt);
            bikeUserService.syncUser(principal);
        } else {
            log.info("Principal is NOT JWT. It is: {}", authentication.getPrincipal().getClass().getName());
        }
        return true;
    }
}
