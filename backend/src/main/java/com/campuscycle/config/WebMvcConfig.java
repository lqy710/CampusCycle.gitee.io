package com.campuscycle.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 商品图片上传目录，与ProductController中的上传路径保持一致
        String uploadDir = System.getProperty("user.dir") + "/src/main/resources/static/upload/";
        
        registry.addResourceHandler("/upload/**")
                .addResourceLocations("file:" + uploadDir)
                .addResourceLocations("classpath:/static/upload/")
                .setCachePeriod(3600);
        
        // 用户头像等上传文件的访问路径
        String uploadsDir = System.getProperty("user.dir") + "/src/main/resources/static/uploads/";
        
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + uploadsDir)
                .addResourceLocations("classpath:/static/upload/")
                .addResourceLocations("classpath:/static/uploads/")
                .setCachePeriod(3600);
    }
}
