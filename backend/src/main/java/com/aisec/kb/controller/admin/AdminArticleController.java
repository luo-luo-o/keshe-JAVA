package com.aisec.kb.controller.admin;

import com.aisec.kb.aop.AuditLog;
import com.aisec.kb.common.PageResult;
import com.aisec.kb.common.Result;
import com.aisec.kb.model.dto.ArticleSaveRequest;
import com.aisec.kb.model.vo.ArticleDetailVO;
import com.aisec.kb.model.vo.ArticleListVO;
import com.aisec.kb.security.RequireAdmin;
import com.aisec.kb.service.ArticleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 后台文章管理接口
 */
@Tag(name = "后台-文章管理")
@RequireAdmin
@RestController
@RequestMapping("/api/v1/admin/articles")
@RequiredArgsConstructor
public class AdminArticleController {

    private final ArticleService articleService;

    @Operation(summary = "后台分页查询文章列表（包含草稿）")
    @GetMapping
    public Result<PageResult<ArticleListVO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {
        return Result.ok(articleService.pageArticles(pageNum, pageSize, keyword, categoryId, null, status));
    }

    @Operation(summary = "获取文章详情用于编辑回显")
    @GetMapping("/{id}")
    public Result<ArticleDetailVO> detail(@PathVariable Long id) {
        return Result.ok(articleService.getAdminDetail(id));
    }

    @Operation(summary = "新增知识文章")
    @AuditLog(module = "文章管理", action = "新增文章")
    @PostMapping(consumes = "application/json")
    public Result<Long> create(@Valid @RequestBody ArticleSaveRequest req) {
        return Result.ok("文章创建成功", articleService.createArticle(req, List.of()));
    }

    @Operation(summary = "修改知识文章")
    @AuditLog(module = "文章管理", action = "修改文章")
    @PutMapping(value = "/{id}", consumes = "application/json")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody ArticleSaveRequest req) {
        articleService.updateArticle(id, req, List.of());
        return Result.ok("文章更新成功", null);
    }

    @AuditLog(module = "文章管理", action = "新增文章及附件")
    @PostMapping(consumes = "multipart/form-data")
    public Result<Long> createWithFiles(@Valid @RequestPart("article") ArticleSaveRequest req,
                                        @RequestPart("files") List<MultipartFile> files) {
        return Result.ok(articleService.createArticle(req, files));
    }

    @AuditLog(module = "文章管理", action = "修改文章及附件")
    @PutMapping(value = "/{id}", consumes = "multipart/form-data")
    public Result<Void> updateWithFiles(@PathVariable Long id,
                                        @Valid @RequestPart("article") ArticleSaveRequest req,
                                        @RequestPart("files") List<MultipartFile> files) {
        articleService.updateArticle(id, req, files);
        return Result.ok("文章更新成功", null);
    }

    @AuditLog(module = "文章管理", action = "审核投稿")
    @PutMapping("/{id}/review")
    public Result<Void> review(@PathVariable Long id, @RequestParam boolean approve) {
        articleService.review(id, approve);
        return Result.ok("审核完成", null);
    }

    @Operation(summary = "删除知识文章（逻辑删除）")
    @AuditLog(module = "文章管理", action = "删除文章")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        articleService.deleteArticle(id);
        return Result.ok("文章已删除", null);
    }
}
