package com.aisec.kb.controller.portal;

import com.aisec.kb.common.PageResult;
import com.aisec.kb.common.Result;
import com.aisec.kb.model.entity.KbCategory;
import com.aisec.kb.model.entity.KbTag;
import com.aisec.kb.model.vo.ArticleDetailVO;
import com.aisec.kb.model.vo.ArticleListVO;
import com.aisec.kb.model.vo.RiskCardVO;
import com.aisec.kb.service.ArticleService;
import com.aisec.kb.service.RiskCardService;
import com.aisec.kb.service.TaxonomyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 前台知识库与风险查询接口
 */
@Tag(name = "前台知识库与风险查询")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PortalKbController {

    private final TaxonomyService taxonomyService;
    private final ArticleService articleService;
    private final RiskCardService riskCardService;

    @Operation(summary = "获取全部知识分类")
    @GetMapping("/categories")
    public Result<List<KbCategory>> categories() {
        return Result.ok(taxonomyService.listCategories());
    }

    @Operation(summary = "获取全部安全标签")
    @GetMapping("/tags")
    public Result<List<KbTag>> tags() {
        return Result.ok(taxonomyService.listTags());
    }

    @Operation(summary = "分页检索已发布文章（支持关键词、分类、多标签筛选）")
    @GetMapping("/articles")
    public Result<PageResult<ArticleListVO>> articles(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) List<Long> tagIds) {
        return Result.ok(articleService.pageArticles(pageNum, pageSize, keyword, categoryId, tagIds, 1));
    }

    @Operation(summary = "获取文章详情（含标签、关联风险卡片、关联附件）")
    @GetMapping("/articles/{id}")
    public Result<ArticleDetailVO> articleDetail(@PathVariable Long id) {
        return Result.ok(articleService.getPortalDetail(id));
    }

    @Operation(summary = "多条件分页查询 AI 安全风险卡片")
    @GetMapping("/risks")
    public Result<PageResult<RiskCardVO>> risks(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String riskLevel,
            @RequestParam(required = false) String threatType) {
        return Result.ok(riskCardService.pageRisks(pageNum, pageSize, keyword, categoryId, riskLevel, threatType));
    }
}
