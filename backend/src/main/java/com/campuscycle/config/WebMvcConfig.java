package com.campuscycle.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 配置静态资源访问路径，支持classpath和文件系统两种方式
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("classpath:/static/upload/")
                .addResourceLocations("file:src/main/resources/static/upload/")
                .setCachePeriod(3600)
                .resourceChain(true);
        
        // 配置用户头像等上传文件的访问路径
        String uploadPath = System.getProperty("user.dir") + "/uploads/";
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadPath)
                .addResourceLocations("file:src/main/resources/static/uploads/")
                .addResourceLocations("classpath:/static/uploads/")
                .addResourceLocations("classpath:/static/upload/")
                .addResourceLocations("file:src/main/resources/static/upload/")
                .setCachePeriod(3600)
                .resourceChain(true);
    }
}