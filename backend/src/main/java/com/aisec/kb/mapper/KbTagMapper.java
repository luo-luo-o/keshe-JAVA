package com.aisec.kb.mapper;

import com.aisec.kb.model.entity.KbTag;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface KbTagMapper extends BaseMapper<KbTag> {

    /**
     * 查询某篇文章关联的全部标签
     */
    @Select("SELECT t.* FROM kb_tag t INNER JOIN kb_article_tag at ON t.id = at.tag_id WHERE at.article_id = #{articleId} ORDER BY t.id ASC")
    List<KbTag> selectTagsByArticleId(@Param("articleId") Long articleId);
}
