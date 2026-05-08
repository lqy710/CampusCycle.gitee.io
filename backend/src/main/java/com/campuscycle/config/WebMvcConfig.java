package com.campuscycle.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;
import org.springframework.web.servlet.resource.ResourceResolverChain;

import jakarta.servlet.http.HttpServletRequest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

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
                .setCachePeriod(3600)
                .resourceChain(true)
                .addResolver(new AvatarResourceResolver());
    }
    
    /**
     * 自定义资源解析器，当头像文件不存在时返回默认头像
     */
    private static class AvatarResourceResolver extends PathResourceResolver {
        @Override
        protected Resource resolveResourceInternal(HttpServletRequest request, String requestPath, java.util.List<? extends org.springframework.core.io.Resource> locations, ResourceResolverChain chain) {
            Resource resource = super.resolveResourceInternal(request, requestPath, locations, chain);
            
            // 如果资源不存在且是头像文件，则返回默认头像
            if (resource == null && requestPath.startsWith("avatars/")) {
                Resource defaultAvatar = getDefaultAvatarResource();
                if (defaultAvatar != null) {
                    return defaultAvatar;
                }
            }
            
            return resource;
        }
        
        private Resource getDefaultAvatarResource() {
            try {
                // 尝试从文件系统加载
                String defaultAvatarPath = System.getProperty("user.dir") + "/src/main/resources/static/uploads/avatars/default-avatar.svg";
                Path path = Paths.get(defaultAvatarPath);
                if (Files.exists(path)) {
                    return new org.springframework.core.io.FileSystemResource(path.toFile());
                }
                
                // 尝试从 classpath 加载
                org.springframework.core.io.Resource classpathResource = 
                    new org.springframework.core.io.ClassPathResource("static/uploads/avatars/default-avatar.svg");
                if (classpathResource.exists()) {
                    return classpathResource;
                }
            } catch (Exception e) {
                // 忽略异常，返回null
            }
            return null;
        }
    }
}
