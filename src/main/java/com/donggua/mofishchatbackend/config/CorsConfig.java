package com.donggua.mofishchatbackend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")  // 允许跨域的路径，/** 表示所有路径
                .allowedOriginPatterns("*") // 允许访问的域名，可以设置多个
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // 允许的请求方法
                .allowedHeaders("*")  // 允许的请求头
                .allowCredentials(true) // 是否允许携带cookie
                .maxAge(3600);  // 预检请求的缓存时间（秒）
    }
}
