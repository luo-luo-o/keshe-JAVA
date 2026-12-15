package com.aisec.kb.controller.admin;

import com.aisec.kb.common.PageResult;
import com.aisec.kb.common.Result;
import com.aisec.kb.model.entity.SysAuditLog;
import com.aisec.kb.model.vo.DashboardStatsVO;
import com.aisec.kb.security.RequireAdmin;
import com.aisec.kb.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 后台数据概览与操作审计日志接口
 */
@Tag(name = "后台-概览与审计日志")
@RequireAdmin
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final DashboardService dashboardService;

    @Operation(summary = "获取平台数据统计概览")
    @GetMapping("/dashboard/stats")
    public Result<DashboardStatsVO> stats() {
        return Result.ok(dashboardService.getStats());
    }

    @Operation(summary = "分页查询后台操作审计日志")
    @GetMapping("/audit-logs")
    public Result<PageResult<SysAuditLog>> auditLogs(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String operatorName) {
        return Result.ok(dashboardService.pageAuditLogs(pageNum, pageSize, module, operatorName));
    }
}
