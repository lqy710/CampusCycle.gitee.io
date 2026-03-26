package com.campuscycle.controller;

import com.campuscycle.common.ResponseResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private static final int MAX_POSTER_WIDTH = 800;
    private static final int MAX_POSTER_HEIGHT = 400;
    
    @PostMapping("/upload")
    public ResponseResult<?> uploadFile(
            @RequestParam("file") MultipartFile file) {
        try {
            if (file == null || file.isEmpty()) {
                return ResponseResult.error(400, "文件不能为空");
            }

            if (file.getSize() > 10 * 1024 * 1024) {
                return ResponseResult.error(400, "文件大小不能超过10MB");
            }

            String originalFilename = file.getOriginalFilename();
            String contentType = file.getContentType();

            String fileName = System.currentTimeMillis() + "_" + 
                           UUID.randomUUID().toString().substring(0, 8) + "_" + 
                           originalFilename;

            String uploadPath = System.getProperty("user.dir") + "/src/main/resources/static/upload/";

            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            File dest = new File(uploadPath + fileName);
            file.transferTo(dest);

            String fileUrl = "/upload/" + fileName;

            Map<String, Object> resultData = new HashMap<>();
            resultData.put("fileUrl", fileUrl);
            resultData.put("fileName", originalFilename);
            resultData.put("fileSize", file.getSize());
            resultData.put("contentType", contentType);
            
            return ResponseResult.success(resultData);

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseResult.error(500, "文件上传失败：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error(500, "上传失败：" + e.getMessage());
        }
    }

    @PostMapping("/upload/image")
    public ResponseResult<?> uploadImage(
            @RequestParam(value = "image", required = false) MultipartFile imageFile,
            @RequestParam(value = "file", required = false) MultipartFile file) {
        try {
            MultipartFile uploadFile = imageFile != null ? imageFile : file;
            
            if (uploadFile == null || uploadFile.isEmpty()) {
                return ResponseResult.error(400, "图片不能为空");
            }

            String contentType = uploadFile.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return ResponseResult.error(400, "请选择图片文件");
            }

            if (uploadFile.getSize() > 10 * 1024 * 1024) {
                return ResponseResult.error(400, "图片大小不能超过10MB");
            }

            String originalFilename = uploadFile.getOriginalFilename();
            String extension = "jpg";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf(".") + 1).toLowerCase();
                if (!extension.equals("png") && !extension.equals("jpg") && !extension.equals("jpeg") && !extension.equals("gif")) {
                    extension = "jpg";
                }
            }

            String fileName = System.currentTimeMillis() + "_" + 
                           UUID.randomUUID().toString().substring(0, 8) + 
                           (originalFilename != null ? "_" + originalFilename : "." + extension);

            String uploadPath = System.getProperty("user.dir") + "/src/main/resources/static/upload/";

            File uploadDir = new File(uploadPath);
            if (!uploadDir.exists()) {
                uploadDir.mkdirs();
            }

            BufferedImage originalImage = ImageIO.read(uploadFile.getInputStream());
            if (originalImage == null) {
                return ResponseResult.error(400, "无法读取图片文件");
            }

            int originalWidth = originalImage.getWidth();
            int originalHeight = originalImage.getHeight();
            
            int newWidth = originalWidth;
            int newHeight = originalHeight;
            
            if (originalWidth > MAX_POSTER_WIDTH || originalHeight > MAX_POSTER_HEIGHT) {
                double widthRatio = (double) MAX_POSTER_WIDTH / originalWidth;
                double heightRatio = (double) MAX_POSTER_HEIGHT / originalHeight;
                double ratio = Math.min(widthRatio, heightRatio);
                
                newWidth = (int) (originalWidth * ratio);
                newHeight = (int) (originalHeight * ratio);
            }

            BufferedImage resizedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2d = resizedImage.createGraphics();
            g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.drawImage(originalImage, 0, 0, newWidth, newHeight, null);
            g2d.dispose();

            File dest = new File(uploadPath + fileName);
            String formatName = extension.equals("png") ? "png" : "jpg";
            ImageIO.write(resizedImage, formatName, dest);

            String imageUrl = "/upload/" + fileName;

            Map<String, Object> resultData = new HashMap<>();
            resultData.put("imageUrl", imageUrl);
            resultData.put("fileName", originalFilename);
            resultData.put("fileSize", dest.length());
            resultData.put("contentType", contentType);
            resultData.put("originalWidth", originalWidth);
            resultData.put("originalHeight", originalHeight);
            resultData.put("newWidth", newWidth);
            resultData.put("newHeight", newHeight);
            
            return ResponseResult.success(resultData);

        } catch (IOException e) {
            e.printStackTrace();
            return ResponseResult.error(500, "图片上传失败：" + e.getMessage());
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseResult.error(500, "上传失败：" + e.getMessage());
        }
    }
}
