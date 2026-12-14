package com.aisec.kb.controller.portal;

import com.aisec.kb.common.PageResult;
import com.aisec.kb.common.Result;
import com.aisec.kb.model.dto.CommentCreateRequest;
import com.aisec.kb.model.vo.CommentVO;
import com.aisec.kb.service.CommentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 前台评论接口
 */
@Tag(name = "前台评论互动")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PortalCommentController {

    private final CommentService commentService;

    @Operation(summary = "查询指定文章已审核通过的评论")
    @GetMapping("/articles/{id}/comments")
    public Result<List<CommentVO>> listByArticle(@PathVariable Long id) {
        return Result.ok(commentService.listApprovedByArticle(id));
    }

    @Operation(summary = "发表评论（需登录，提交后进入待审核状态）")
    @PostMapping("/comments")
    public Result<Long> create(@Valid @RequestBody CommentCreateRequest req) {
        return Result.ok("评论已提交，等待管理员审核后展示", commentService.createComment(req));
    }

    @Operation(summary = "查询我的评论及审核状态（需登录）")
    @GetMapping("/comments/mine")
    public Result<PageResult<CommentVO>> mine(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        return Result.ok(commentService.pageMyComments(pageNum, pageSize));
    }
}
