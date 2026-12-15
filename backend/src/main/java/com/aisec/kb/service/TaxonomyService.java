package com.aisec.kb.service;

import com.aisec.kb.config.CacheService;
import com.aisec.kb.mapper.KbCategoryMapper;
import com.aisec.kb.mapper.KbTagMapper;
import com.aisec.kb.model.entity.KbCategory;
import com.aisec.kb.model.entity.KbTag;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

/**
 * 分类与标签服务（使用 Redis 缓存基础字典数据）
 */
@Service
@RequiredArgsConstructor
public class TaxonomyService {

    private final KbCategoryMapper categoryMapper;
    private final KbTagMapper tagMapper;
    private final CacheService cacheService;

    /**
     * 查询所有安全知识分类（按 sortOrder 升序，走 Redis 缓存）
     */
    public List<KbCategory> listCategories() {
        List<KbCategory> cached = cacheService.get(
                CacheService.KEY_CATEGORIES,
                new TypeReference<List<KbCategory>>() {}
        );
        if (cached != null) {
            return cached;
        }
        List<KbCategory> list = categoryMapper.selectList(
                new LambdaQueryWrapper<KbCategory>().orderByAsc(KbCategory::getSortOrder, KbCategory::getId)
        );
        cacheService.set(CacheService.KEY_CATEGORIES, list, Duration.ofMinutes(30));
        return list;
    }

    /**
     * 查询所有标签（走 Redis 缓存）
     */
    public List<KbTag> listTags() {
        List<KbTag> cached = cacheService.get(
                CacheService.KEY_TAGS,
                new TypeReference<List<KbTag>>() {}
        );
        if (cached != null) {
            return cached;
        }
        List<KbTag> list = tagMapper.selectList(
                new LambdaQueryWrapper<KbTag>().orderByAsc(KbTag::getId)
        );
        cacheService.set(CacheService.KEY_TAGS, list, Duration.ofMinutes(30));
        return list;
    }
}
