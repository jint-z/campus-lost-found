package com.example.lostfound.controller;

import com.example.lostfound.common.Result;
import com.example.lostfound.dto.CommentCreateDTO;
import com.example.lostfound.exception.BusinessException;
import com.example.lostfound.service.CommentService;
import com.example.lostfound.utils.UserContext;
import com.example.lostfound.vo.CommentVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 留言接口
 */
@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    /**
     * 发布留言
     */
    @PostMapping
    public Result<Void> create(@Valid @RequestBody CommentCreateDTO dto) {
        Long userId = getLoginUserId();
        commentService.create(userId, dto);
        return Result.success("留言成功", null);
    }

    /**
     * 查询某条信息下的留言（无需登录）
     */
    @GetMapping("/item/{itemId}")
    public Result<List<CommentVO>> listByItemId(@PathVariable Long itemId) {
        List<CommentVO> list = commentService.listByItemId(itemId);
        return Result.success(list);
    }

    /**
     * 删除留言
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Long userId = getLoginUserId();
        commentService.delete(userId, id);
        return Result.success("删除成功", null);
    }

    private Long getLoginUserId() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        return userId;
    }
}
