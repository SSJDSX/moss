package com.fycs.smartrecruit.common;

import com.fycs.smartrecruit.interceptor.AuthInterceptor;
import com.fycs.smartrecruit.utils.LocalFileStorageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/sys/user/login",
                        "/sys/user/register",
                        "/sys/user/test",
                        "/sys/user/error",
                        "/files/**",
                        "/",
                        "/index.html",
                        "/admin/**",
                        "/favicon.ico",
                        "/error"
                );
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/files/**")
                .addResourceLocations(LocalFileStorageUtil.getRootDir().toUri().toString());
    }
}
