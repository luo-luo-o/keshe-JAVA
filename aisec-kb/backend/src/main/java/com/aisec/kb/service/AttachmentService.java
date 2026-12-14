package com.aisec.kb.service;

import com.aisec.kb.common.ErrorCode;
import com.aisec.kb.common.PageResult;
import com.aisec.kb.config.CacheService;
import com.aisec.kb.exception.BusinessException;
import com.aisec.kb.mapper.KbAttachmentMapper;
import com.aisec.kb.model.entity.KbAttachment;
import com.aisec.kb.security.UserContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * 安全报告与标准规范附件服务
 * 安全要点：后缀白名单校验、20MB 大小限制、UUID 重命名与路径规范化防目录穿越
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AttachmentService {

    /** 允许上传的安全文档后缀白名单 */
    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".pdf", ".doc", ".docx", ".md");

    private final KbAttachmentMapper attachmentMapper;
    private final CacheService cacheService;

    @Value("${aisec.upload.base-dir:./uploads}")
    private String uploadBaseDir;

    @Value("${aisec.upload.max-size-bytes:20971520}")
    private long maxSizeBytes;

    /**
     * 分页查询附件列表（支持按文档类型与文件名关键词筛选）
     */
    public PageResult<KbAttachment> pageFiles(int pageNum, int pageSize, String docType, String keyword) {
        PageHelper.startPage(pageNum, pageSize);
        LambdaQueryWrapper<KbAttachment> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(docType)) {
            wrapper.eq(KbAttachment::getDocType, docType.trim());
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.like(KbAttachment::getOriginalName, keyword.trim());
        }
        wrapper.orderByDesc(KbAttachment::getCreateTime, KbAttachment::getId);
        List<KbAttachment> list = attachmentMapper.selectList(wrapper);
        return PageResult.of(new PageInfo<>(list));
    }

    /**
     * 后台上传安全文档附件
     */
    public KbAttachment uploadFile(MultipartFile file, Long articleId, String docType) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "上传文件不能为空");
        }
        if (file.getSize() > maxSizeBytes) {
            throw new BusinessException(ErrorCode.FILE_ERROR, "文件大小超过 20MB 限制");
        }

        String rawName = file.getOriginalFilename();
        String originalName = StringUtils.cleanPath(rawName != null ? rawName : "unknown");
        int dotIndex = originalName.lastIndexOf('.');
        String ext = dotIndex >= 0 ? originalName.substring(dotIndex).toLowerCase() : "";
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new BusinessException(ErrorCode.FILE_ERROR, "仅允许上传 .pdf / .doc / .docx / .md 格式文档");
        }

        // UUID 重命名并校验解析后的绝对路径位于上传根目录内，防止路径穿越攻击
        String storedName = UUID.randomUUID().toString().replace("-", "") + ext;
        Path basePath = Paths.get(uploadBaseDir).toAbsolutePath().normalize();
        Path targetPath = basePath.resolve(storedName).normalize();
        if (!targetPath.startsWith(basePath)) {
            throw new BusinessException(ErrorCode.FILE_ERROR, "非法文件路径");
        }

        try {
            Files.createDirectories(basePath);
            file.transferTo(targetPath.toFile());
        } catch (IOException ex) {
            log.error("保存上传文件失败", ex);
            throw new BusinessException(ErrorCode.FILE_ERROR, "文件保存失败");
        }

        String normalizedDocType = "STANDARD_DOC".equalsIgnoreCase(docType) ? "STANDARD_DOC" : "SECURITY_REPORT";
        KbAttachment entity = new KbAttachment();
        entity.setArticleId(articleId);
        entity.setOriginalName(originalName);
        entity.setStoredName(storedName);
        entity.setFilePath(storedName);
        entity.setFileSize(file.getSize());
        entity.setFileExt(ext);
        entity.setDocType(normalizedDocType);
        entity.setDownloadCount(0L);
        entity.setUploaderId(UserContext.getUserId());
        attachmentMapper.insert(entity);

        cacheService.delete(CacheService.KEY_DASHBOARD_STATS);
        if (articleId != null) {
            cacheService.delete(CacheService.KEY_ARTICLE_DETAIL_PREFIX + articleId);
        }
        return entity;
    }

    /**
     * 前台下载或在线预览附件（inline=true 为浏览器内联预览，false 为附件下载）
     */
    public ResponseEntity<Resource> downloadFile(Long id, boolean inline) {
        KbAttachment attachment = attachmentMapper.selectById(id);
        if (attachment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "附件记录不存在");
        }

        Path basePath = Paths.get(uploadBaseDir).toAbsolutePath().normalize();
        Path targetPath = basePath.resolve(attachment.getStoredName()).normalize();
        if (!targetPath.startsWith(basePath) || !Files.exists(targetPath)) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "磁盘文件不存在，可能已被清理");
        }

        // 累加下载/预览次数
        attachmentMapper.incrementDownloadCount(id);

        MediaType mediaType = resolveMediaType(attachment.getFileExt());
        ContentDisposition disposition = (inline ? ContentDisposition.inline() : ContentDisposition.attachment())
                .filename(attachment.getOriginalName(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(new FileSystemResource(targetPath));
    }

    /**
     * 后台删除附件记录及磁盘文件
     */
    public void deleteFile(Long id) {
        KbAttachment existing = attachmentMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "附件不存在");
        }
        attachmentMapper.deleteById(id);

        // 同步清理磁盘文件
        try {
            Path basePath = Paths.get(uploadBaseDir).toAbsolutePath().normalize();
            Path targetPath = basePath.resolve(existing.getStoredName()).normalize();
            if (targetPath.startsWith(basePath)) {
                Files.deleteIfExists(targetPath);
            }
        } catch (IOException ex) {
            log.warn("删除磁盘附件失败(id={}): {}", id, ex.getMessage());
        }

        cacheService.delete(CacheService.KEY_DASHBOARD_STATS);
        if (existing.getArticleId() != null) {
            cacheService.delete(CacheService.KEY_ARTICLE_DETAIL_PREFIX + existing.getArticleId());
        }
    }

    private MediaType resolveMediaType(String ext) {
        if (".pdf".equalsIgnoreCase(ext)) {
            return MediaType.APPLICATION_PDF;
        }
        if (".md".equalsIgnoreCase(ext)) {
            return new MediaType("text", "markdown", StandardCharsets.UTF_8);
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }
}
