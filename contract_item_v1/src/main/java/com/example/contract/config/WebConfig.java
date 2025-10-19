package com.example.contract.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 获取项目根目录的绝对路径
        String uploadsDir = System.getProperty("user.dir") + File.separator + "uploads" + File.separator;
        
        // 将/uploads/**请求映射到实际的uploads目录
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadsDir);
        
        // 保留默认的静态资源映射
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/", "classpath:/public/", "classpath:/resources/", "classpath:/META-INF/resources/");
    }
} 