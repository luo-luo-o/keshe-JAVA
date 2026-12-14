package com.aisec.kb.controller.portal;

import com.aisec.kb.common.PageResult;
import com.aisec.kb.common.Result;
import com.aisec.kb.model.entity.KbAttachment;
import com.aisec.kb.service.AttachmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 前台安全报告与标准文档库接口
 */
@Tag(name = "前台安全文档库")
@RestController
@RequestMapping("/api/v1/files")
@RequiredArgsConstructor
public class PortalFileController {

    private final AttachmentService attachmentService;

    @Operation(summary = "分页查询安全文档列表")
    @GetMapping
    public Result<PageResult<KbAttachment>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String docType,
            @RequestParam(required = false) String keyword) {
        return Result.ok(attachmentService.pageFiles(pageNum, pageSize, docType, keyword));
    }

    @Operation(summary = "下载或在线预览附件（inline=true 表示在线预览）")
    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> download(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean inline) {
        return attachmentService.downloadFile(id, inline);
    }
}
