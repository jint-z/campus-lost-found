package com.example.lostfound.controller;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.common.Result;
import com.example.lostfound.dto.LostItemCreateDTO;
import com.example.lostfound.dto.LostItemUpdateDTO;
import com.example.lostfound.exception.BusinessException;
import com.example.lostfound.service.LostItemService;
import com.example.lostfound.utils.UserContext;
import com.example.lostfound.vo.LostItemVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 失物招领信息接口
 */
@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class LostItemController {

    private final LostItemService lostItemService;

    /**
     * 发布信息
     */
    @PostMapping
    public Result<Void> create(@Valid @RequestBody LostItemCreateDTO dto) {
        Long userId = getLoginUserId();
        lostItemService.create(userId, dto);
        return Result.success("发布成功", null);
    }

    /**
     * 分页查询信息列表（无需登录）
     */
    @GetMapping
    public Result<PageResult<LostItemVO>> list(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Integer type,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String keyword) {
        PageResult<LostItemVO> result = lostItemService.page(page, pageSize, type, category, status, keyword);
        return Result.success(result);
    }

    /**
     * 查询详情（无需登录）
     */
    @GetMapping("/{id}")
    public Result<LostItemVO> detail(@PathVariable Long id) {
        LostItemVO vo = lostItemService.getDetail(id);
        return Result.success(vo);
    }

    /**
     * 修改信息
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id,
                                @Valid @RequestBody LostItemUpdateDTO dto) {
        Long userId = getLoginUserId();
        lostItemService.update(userId, id, dto);
        return Result.success("修改成功", null);
    }

    /**
     * 删除信息
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = getLoginUserId();
        lostItemService.delete(userId, id);
        return Result.success("删除成功", null);
    }

    /**
     * 标记已完成
     */
    @PutMapping("/{id}/finish")
    public Result<Void> finish(@PathVariable Long id) {
        Long userId = getLoginUserId();
        lostItemService.finish(userId, id);
        return Result.success("操作成功", null);
    }

    /**
     * 查询我的发布
     */
    @GetMapping("/my")
    public Result<PageResult<LostItemVO>> myItems(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = getLoginUserId();
        PageResult<LostItemVO> result = lostItemService.myItems(userId, page, pageSize);
        return Result.success(result);
    }

    /**
     * 获取当前登录用户ID（未登录则抛出异常）
     */
    private Long getLoginUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return userId;
    }
}
