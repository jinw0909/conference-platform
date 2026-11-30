package com.blocksquare.conference.global.config;

import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.Set;

@Configuration
@Profile("local")
public class SwaggerConfig implements WebMvcConfigurer {

    @Override
    public void addInterceptors(InterceptorRegistry registry) {

        registry.addInterceptor(new HandlerInterceptor() {

            @Override
            public boolean preHandle(
                    HttpServletRequest request,
                    HttpServletResponse response,
                    Object handler
            ) {

                CsrfToken csrfToken = (CsrfToken)
                        request.getAttribute(CsrfToken.class.getName());

                if (csrfToken != null) {

                    ResponseCookie cookie = ResponseCookie
                            .from("SWAGGER-CSRF", csrfToken.getToken())
                            .path("/")
                            .httpOnly(false)
                            .secure(request.isSecure())
                            .sameSite("Strict")
                            .build();

                    response.addHeader(
                            HttpHeaders.SET_COOKIE,
                            cookie.toString()
                    );
                }

                return true;
            }
        }).addPathPatterns(
                "/docs",
                "/swagger-ui/index.html",
                "/v3/api-docs/swagger-config"
        );
    }
}