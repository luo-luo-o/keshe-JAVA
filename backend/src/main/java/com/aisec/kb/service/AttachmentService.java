package com.aisec.kb.service;

import com.aisec.kb.common.ErrorCode;
import com.aisec.kb.common.PageResult;
import com.aisec.kb.exception.BusinessException;
import com.aisec.kb.mapper.KbAttachmentMapper;
import com.aisec.kb.mapper.KbArticleMapper;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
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

    private final KbArticleMapper articleMapper;
    private final KbAttachmentMapper attachmentMapper;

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
        wrapper.inSql(KbAttachment::getArticleId, "SELECT id FROM kb_article WHERE status=1 AND is_deleted=0");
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

    void addFiles(Long articleId, List<MultipartFile> files, List<String> types) {
        if (files.isEmpty()) return;
        if (types == null || types.size() != files.size()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "请为每个附件选择文档类型");
        }
        for (int i = 0; i < files.size(); i++) {
            uploadFile(files.get(i), articleId, types.get(i));
        }
    }

    private void uploadFile(MultipartFile file, Long articleId, String docType) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "上传文件不能为空");
        }
        if (file.getSize() > maxSizeBytes) {
            throw new BusinessException(ErrorCode.FILE_ERROR, "文件大小超过 20MB 限制");
        }

        String rawName = file.getOriginalFilename();
        String originalName = StringUtils.cleanPath(rawName != null ? rawName : "unknown");
        if (originalName.length() > 255 || originalName.contains("/") || originalName.chars().anyMatch(Character::isISOControl)) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "附件名称过长或含非法字符");
        }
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

        cleanupAfterTransaction(targetPath, false);
        long size = file.getSize();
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
        entity.setFileSize(size);
        entity.setFileExt(ext);
        entity.setDocType(normalizedDocType);
        entity.setDownloadCount(0L);
        entity.setUploaderId(UserContext.getUserId());
        attachmentMapper.insert(entity);
    }

    /**
     * 前台下载或在线预览附件（inline=true 为浏览器内联预览，false 为附件下载）
     */
    public ResponseEntity<Resource> downloadFile(Long id, boolean inline) {
        KbAttachment attachment = attachmentMapper.selectById(id);
        if (attachment == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "附件记录不存在");
        }

        var article = attachment.getArticleId() == null ? null : articleMapper.selectById(attachment.getArticleId());
        var viewer = UserContext.get();
        if (article == null || (article.getStatus() != 1 &&
                (viewer == null || (!viewer.isAdmin() && !viewer.getUserId().equals(article.getAuthorId()))))) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "附件不存在或尚未公开");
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
                .header("X-Content-Type-Options", "nosniff")
                .header(HttpHeaders.CACHE_CONTROL, "private, no-store")
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(new FileSystemResource(targetPath));
    }

    void removeFiles(Long articleId, List<Long> ids) {
        if (ids == null || ids.isEmpty()) return;
        var files = attachmentMapper.selectList(new LambdaQueryWrapper<KbAttachment>()
                .eq(KbAttachment::getArticleId, articleId).in(KbAttachment::getId, ids));
        if (files.size() != ids.size()) {
            throw new BusinessException(ErrorCode.CONFLICT, "附件已变更或不属于本文，请刷新重试");
        }
        files.forEach(this::deleteFile);
    }

    void removeAll(Long articleId) {
        attachmentMapper.selectList(new LambdaQueryWrapper<KbAttachment>()
                .eq(KbAttachment::getArticleId, articleId)).forEach(this::deleteFile);
    }

    private void deleteFile(KbAttachment file) {
        attachmentMapper.deleteById(file.getId());
        Path base = Paths.get(uploadBaseDir).toAbsolutePath().normalize();
        Path path = base.resolve(file.getStoredName()).normalize();
        if (base.equals(path.getParent())) cleanupAfterTransaction(path, true);
    }

    // 新文件在事务回滚时清理，旧文件在事务提交后清理。
    private void cleanupAfterTransaction(Path path, boolean onCommit) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != (onCommit ? STATUS_COMMITTED : STATUS_ROLLED_BACK)) return;
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ex) {
                    log.warn("清理附件失败: {}", path, ex);
                }
            }
        });
    }

    private MediaType resolveMediaType(String ext) {
        if (".pdf".equalsIgnoreCase(ext)) {
            return MediaType.APPLICATION_PDF;
        }
        if (".md".equalsIgnoreCase(ext)) {
            return new MediaType("text", "plain", StandardCharsets.UTF_8);
        }
        return MediaType.APPLICATION_OCTET_STREAM;
    }
}
