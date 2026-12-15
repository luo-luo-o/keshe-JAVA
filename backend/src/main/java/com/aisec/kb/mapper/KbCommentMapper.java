package com.aisec.kb.mapper;

import com.aisec.kb.model.entity.KbComment;
import com.aisec.kb.model.vo.CommentVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface KbCommentMapper extends BaseMapper<KbComment> {

    List<CommentVO> selectCommentList(@Param("articleId") Long articleId,
                                      @Param("userId") Long userId,
                                      @Param("auditStatus") Integer auditStatus);
}
