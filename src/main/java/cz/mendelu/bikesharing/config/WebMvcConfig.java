package cz.mendelu.bikesharing.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final UserSyncInterceptor userSyncInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(userSyncInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns("/login", "/", "/styles.css", "/app.js", "/keycloak-auth.js");
    }
}
