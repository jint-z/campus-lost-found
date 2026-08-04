package com.example.lostfound.controller;

import com.example.lostfound.common.Result;
import com.example.lostfound.exception.BusinessException;
import com.example.lostfound.utils.UserContext;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 图片上传接口
 */
@Slf4j
@RestController
@RequestMapping("/api/upload")
public class FileController {

    /** 上传目录（application.yml 可配置） */
    @Value("${app.upload-dir:./uploads}")
    private String uploadDir;

    /** 允许的图片扩展名 */
    private static final List<String> ALLOWED_EXT = List.of(".jpg", ".jpeg", ".png", ".gif", ".webp");

    /**
     * 上传图片，返回可访问的 URL
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Result<Map<String, String>> upload(@RequestParam("file") MultipartFile file,
                                              HttpServletRequest request) {
        // 仅登录用户可上传
        if (UserContext.getUserId() == null) {
            throw new BusinessException(401, "请先登录");
        }

        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的图片");
        }

        String originalName = file.getOriginalFilename();
        String ext = "";
        if (originalName != null && originalName.contains(".")) {
            ext = originalName.substring(originalName.lastIndexOf('.')).toLowerCase();
        }
        if (!ALLOWED_EXT.contains(ext)) {
            throw new BusinessException("仅支持 jpg / jpeg / png / gif / webp 格式的图片");
        }
        // 扩展名白名单已做主要校验，Content-Type 仅拦截明确非图片的类型
        // （部分客户端上传时会把 Content-Type 置为 application/octet-stream）
        String contentType = file.getContentType();
        if (contentType != null
                && !contentType.startsWith("image/")
                && !"application/octet-stream".equalsIgnoreCase(contentType)) {
            throw new BusinessException("请上传图片文件");
        }

        // 转成绝对路径：MultipartFile.transferTo 对相对路径会解析到 Tomcat 临时目录
        File dir = new File(uploadDir).getAbsoluteFile();
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BusinessException("上传目录创建失败");
        }

        String filename = UUID.randomUUID().toString().replace("-", "") + ext;
        try {
            file.transferTo(new File(dir, filename));
        } catch (Exception e) {
            log.error("文件保存失败", e);
            throw new BusinessException("图片保存失败，请稍后重试");
        }

        // 返回完整可访问 URL；反向代理（nginx/Caddy）时优先使用转发头，保证 HTTPS 下链接正确
        String proto = request.getHeader("X-Forwarded-Proto");
        String host = request.getHeader("X-Forwarded-Host");
        String baseUrl;
        if (host != null && !host.isBlank()) {
            baseUrl = (proto != null && !proto.isBlank() ? proto : request.getScheme()) + "://" + host;
        } else {
            baseUrl = request.getScheme() + "://" + request.getServerName() + ":" + request.getServerPort();
        }
        return Result.success("上传成功", Map.of("url", baseUrl + "/uploads/" + filename));
    }
}
