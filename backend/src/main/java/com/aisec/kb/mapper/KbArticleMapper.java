package com.aisec.kb.mapper;

import com.aisec.kb.model.entity.KbArticle;
import com.aisec.kb.model.vo.ArticleDetailVO;
import com.aisec.kb.model.vo.ArticleListVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

import java.util.List;
import java.util.Map;

public interface KbArticleMapper extends BaseMapper<KbArticle> {

    /**
     * 多条件查询文章列表（支持关键词、分类、多标签 EXISTS 动态 SQL，不查询 content 字段）
     */
    List<ArticleListVO> selectArticleList(@Param("keyword") String keyword,
                                          @Param("categoryId") Long categoryId,
                                          @Param("tagIds") List<Long> tagIds,
                                          @Param("status") Integer status);

    /**
     * 查询单篇文章详情（含分类名、作者名与正文）
     */
    ArticleDetailVO selectArticleDetail(@Param("id") Long id,
                                        @Param("onlyPublished") boolean onlyPublished);

    /**
     * 累加文章浏览次数
     */
    @Update("UPDATE kb_article SET view_count = view_count + #{delta} WHERE id = #{articleId} AND is_deleted = 0")
    int incrementViewCount(@Param("articleId") Long articleId, @Param("delta") long delta);

    /**
     * 统计所有未删除文章的总浏览量
     */
    Long selectTotalViews();

    /**
     * 按分类统计文章数量
     */
    List<Map<String, Object>> selectCategoryArticleStats();
}
