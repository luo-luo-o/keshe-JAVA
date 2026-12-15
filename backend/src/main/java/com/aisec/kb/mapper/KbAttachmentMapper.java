package com.aisec.kb.mapper;

import com.aisec.kb.model.entity.KbAttachment;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface KbAttachmentMapper extends BaseMapper<KbAttachment> {

    @Update("UPDATE kb_attachment SET download_count = download_count + 1 WHERE id = #{id}")
    int incrementDownloadCount(@Param("id") Long id);
}
