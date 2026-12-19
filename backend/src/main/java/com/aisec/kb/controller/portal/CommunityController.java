package com.aisec.kb.controller.portal;

import com.aisec.kb.common.*;
import com.aisec.kb.exception.BusinessException;
import com.aisec.kb.mapper.KbCategoryMapper;
import com.aisec.kb.model.dto.ArticleSaveRequest;
import com.aisec.kb.model.vo.ArticleDetailVO;
import com.aisec.kb.security.UserContext;
import com.aisec.kb.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CommunityController {
    private final CommunityService community;
    private final ArticleService articles;
    private final KbCategoryMapper categories;

    @PostMapping(value = "/me/articles", consumes = "application/json")
    public Result<Long> submit(@Valid @RequestBody ArticleSaveRequest req) {
        return submitWithFiles(req, List.of());
    }

    @PostMapping(value = "/me/articles", consumes = "multipart/form-data")
    public Result<Long> submitWithFiles(@Valid @RequestPart("article") ArticleSaveRequest req,
                                        @RequestPart("files") List<MultipartFile> files) {
        if (categories.selectById(req.getCategoryId()) == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "请选择有效分类");
        }
        req.setStatus(2);
        req.setRemovedAttachmentIds(null);
        return Result.ok(articles.createArticle(req, files));
    }

    @GetMapping("/me/articles/{id}")
    public Result<ArticleDetailVO> preview(@PathVariable Long id) {
        var article = articles.getAdminDetail(id);
        if (!article.getAuthorId().equals(UserContext.getUserId())) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        return Result.ok(article);
    }

    @GetMapping("/users/{id}")
    public Result<Map<String,Object>> profile(@PathVariable Long id) {
        return Result.ok(community.profile(id));
    }

    @GetMapping("/articles/{id}/likes")
    public Result<Map<String,Object>> likes(@PathVariable Long id) {
        return Result.ok(community.likes(id));
    }

    @PutMapping("/me/likes/{id}")
    public Result<Map<String,Object>> like(@PathVariable Long id, @RequestParam boolean liked) {
        return Result.ok(community.setLike(id, liked));
    }

    @GetMapping("/alerts")
    public Result<List<Map<String,Object>>> alerts() {
        return Result.ok(community.alerts());
    }
}
