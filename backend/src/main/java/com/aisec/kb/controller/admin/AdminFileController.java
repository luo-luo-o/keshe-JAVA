package com.aisec.kb.controller.admin;

import com.aisec.kb.aop.AuditLog;
import com.aisec.kb.common.PageResult;
import com.aisec.kb.common.Result;
import com.aisec.kb.model.entity.KbAttachment;
import com.aisec.kb.security.RequireAdmin;
import com.aisec.kb.service.AttachmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * 后台附件与安全文档管理接口
 */
@Tag(name = "后台-附件管理")
@RequireAdmin
@RestController
@RequestMapping("/api/v1/admin/files")
@RequiredArgsConstructor
public class AdminFileController {

    private final AttachmentService attachmentService;

    @Operation(summary = "后台分页查询附件列表")
    @GetMapping
    public Result<PageResult<KbAttachment>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String docType,
            @RequestParam(required = false) String keyword) {
        return Result.ok(attachmentService.pageFiles(pageNum, pageSize, docType, keyword));
    }

    @Operation(summary = "上传安全报告或标准文档（白名单 .pdf/.doc/.docx/.md，上限 20MB）")
    @AuditLog(module = "附件管理", action = "上传附件")
    @PostMapping
    public Result<KbAttachment> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "articleId", required = false) Long articleId,
            @RequestParam(value = "docType", defaultValue = "SECURITY_REPORT") String docType) {
        return Result.ok("上传成功", attachmentService.uploadFile(file, articleId, docType));
    }

    @Operation(summary = "删除附件记录与磁盘文件")
    @AuditLog(module = "附件管理", action = "删除附件")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        attachmentService.deleteFile(id);
        return Result.ok("附件已删除", null);
    }
}
