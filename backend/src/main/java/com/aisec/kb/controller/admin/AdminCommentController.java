package com.aisec.kb.controller.admin;

import com.aisec.kb.aop.AuditLog;
import com.aisec.kb.common.PageResult;
import com.aisec.kb.common.Result;
import com.aisec.kb.model.dto.CommentAuditRequest;
import com.aisec.kb.model.vo.CommentVO;
import com.aisec.kb.security.RequireAdmin;
import com.aisec.kb.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 后台评论审核接口
 */
@Tag(name = "后台-评论审核")
@RequireAdmin
@RestController
@RequestMapping("/api/v1/admin/comments")
@RequiredArgsConstructor
public class AdminCommentController {

    private final CommentService commentService;

    @Operation(summary = "分页查询全部评论（可按审核状态筛选）")
    @GetMapping
    public Result<PageResult<CommentVO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer auditStatus) {
        return Result.ok(commentService.pageAdminComments(pageNum, pageSize, auditStatus));
    }

    @Operation(summary = "审核评论（通过或驳回）")
    @AuditLog(module = "评论审核", action = "审核评论")
    @PatchMapping("/{id}/audit")
    public Result<Void> audit(@PathVariable Long id, @Valid @RequestBody CommentAuditRequest req) {
        commentService.auditComment(id, req);
        return Result.ok("审核操作已完成", null);
    }
}
