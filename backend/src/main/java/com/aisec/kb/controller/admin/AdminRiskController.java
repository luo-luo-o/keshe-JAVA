package com.aisec.kb.controller.admin;

import com.aisec.kb.aop.AuditLog;
import com.aisec.kb.common.PageResult;
import com.aisec.kb.common.Result;
import com.aisec.kb.model.dto.RiskCardSaveRequest;
import com.aisec.kb.model.vo.RiskCardVO;
import com.aisec.kb.security.RequireAdmin;
import com.aisec.kb.service.RiskCardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 后台风险卡片管理接口
 */
@Tag(name = "后台-风险卡片管理")
@RequireAdmin
@RestController
@RequestMapping("/api/v1/admin/risks")
@RequiredArgsConstructor
public class AdminRiskController {

    private final RiskCardService riskCardService;

    @Operation(summary = "后台分页查询风险卡片")
    @GetMapping
    public Result<PageResult<RiskCardVO>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String riskLevel) {
        return Result.ok(riskCardService.pageRisks(pageNum, pageSize, keyword, categoryId, riskLevel, null));
    }

    @Operation(summary = "新增风险卡片")
    @AuditLog(module = "风险管理", action = "新增风险卡片")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody RiskCardSaveRequest req) {
        return Result.ok("风险卡片创建成功", riskCardService.createRisk(req));
    }

    @Operation(summary = "修改风险卡片")
    @AuditLog(module = "风险管理", action = "修改风险卡片")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @Valid @RequestBody RiskCardSaveRequest req) {
        riskCardService.updateRisk(id, req);
        return Result.ok("风险卡片更新成功", null);
    }

    @Operation(summary = "删除风险卡片")
    @AuditLog(module = "风险管理", action = "删除风险卡片")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        riskCardService.deleteRisk(id);
        return Result.ok("风险卡片已删除", null);
    }
}
