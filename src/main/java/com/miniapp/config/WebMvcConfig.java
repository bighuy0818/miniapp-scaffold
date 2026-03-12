package com.miniapp.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * WebMvc 配置
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtAuthInterceptor jwtAuthInterceptor;

    public WebMvcConfig(JwtAuthInterceptor jwtAuthInterceptor) {
        this.jwtAuthInterceptor = jwtAuthInterceptor;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 文件上传目录静态映射
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:/tmp/miniapp-uploads/");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtAuthInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/swagger-ui/**",
                        "/swagger-ui.html",
                        "/v3/api-docs/**",
                        "/swagger-resources/**",
                        "/doc.html",
                        "/webjars/**",
                        "/auth/login",
                        "/auth/register",
                        "/auth/wechat/login",
                        "/auth/wechat/phone/login",
                        "/auth/wechat/verify/phone",
                        "/auth/wechat/bind/phone",
                        "/test/**",
                        "/product/**",
                        "/uploads/**",
                        "/error"
                );
    }
}
