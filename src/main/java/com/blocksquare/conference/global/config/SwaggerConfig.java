package com.blocksquare.conference.global.config;

import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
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

import java.util.List;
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

    @Bean
    public OpenApiCustomizer loginEndpointCustomizer() {
        return openApi -> {
            ObjectSchema schema = new ObjectSchema();

            schema.addProperty("email",
                    new StringSchema().format("email"));

            schema.addProperty("password",
                    new StringSchema().format("password"));

            schema.setRequired(List.of("email", "password"));

            Operation operation = new Operation()
                    .operationId("adminLogin")
                    .summary("관리자 로그인")
                    .addTagsItem("admin-auth")
                    .requestBody(new RequestBody()
                            .required(true)
                            .content(new Content().addMediaType(
                                    "application/x-www-form-urlencoded",
                                    new MediaType().schema(schema)
                            )))
                    .responses(new ApiResponses()
                            .addApiResponse("302",
                                    new ApiResponse()
                                            .description("로그인 결과에 따른 리다이렉트"))
                            .addApiResponse("403",
                                    new ApiResponse()
                                            .description("CSRF 검증 실패")));

            openApi.path(
                    "/admin/login",
                    new PathItem().post(operation)
            );
        };
    }


    @Bean
    public OpenApiCustomizer logoutEndpointCustomizer() {
        return openApi -> openApi.path(
                "/admin/logout",
                new PathItem().post(
                        new Operation()
                                .operationId("adminLogout")
                                .summary("관리자 로그아웃")
                                .addTagsItem("admin-auth")
                                .responses(new ApiResponses()
                                        .addApiResponse("302",
                                                new ApiResponse()
                                                        .description("로그아웃 성공"))
                                        .addApiResponse("403",
                                                new ApiResponse()
                                                        .description("CSRF 검증 실패"))
                                )
                )
        );
    }
}