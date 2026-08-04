package com.example.lostfound.controller;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.common.Result;
import com.example.lostfound.dto.ClaimCreateDTO;
import com.example.lostfound.exception.BusinessException;
import com.example.lostfound.service.ClaimService;
import com.example.lostfound.utils.UserContext;
import com.example.lostfound.vo.ClaimVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 认领申请接口
 */
@RestController
@RequestMapping("/api/claims")
@RequiredArgsConstructor
public class ClaimController {

    private final ClaimService claimService;

    /**
     * 提交认领申请（需要登录）
     */
    @PostMapping
    public Result<Void> create(@Valid @RequestBody ClaimCreateDTO dto) {
        Long userId = getLoginUserId();
        claimService.create(userId, dto);
        return Result.success("认领申请已提交", null);
    }

    /**
     * 查询某条信息下的认领申请（仅发布者可见）
     */
    @GetMapping("/item/{itemId}")
    public Result<List<ClaimVO>> listByItemId(@PathVariable Long itemId) {
        Long userId = getLoginUserId();
        return Result.success(claimService.listByItemId(userId, itemId));
    }

    /**
     * 分页查询我的认领申请
     */
    @GetMapping("/my")
    public Result<PageResult<ClaimVO>> myClaims(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = getLoginUserId();
        return Result.success(claimService.myClaims(userId, page, pageSize));
    }

    /**
     * 通过认领
     */
    @PutMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        Long userId = getLoginUserId();
        claimService.approve(userId, id);
        return Result.success("已通过认领，信息标记为已完成", null);
    }

    /**
     * 拒绝认领
     */
    @PutMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id) {
        Long userId = getLoginUserId();
        claimService.reject(userId, id);
        return Result.success("已拒绝该认领申请", null);
    }

    /**
     * 撤销自己的认领申请
     */
    @DeleteMapping("/{id}")
    public Result<Void> cancel(@PathVariable Long id) {
        Long userId = getLoginUserId();
        claimService.cancel(userId, id);
        return Result.success("已撤销认领申请", null);
    }

    private Long getLoginUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return userId;
    }
}
