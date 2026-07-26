package com.example.lostfound.service;

import com.example.lostfound.dto.CommentCreateDTO;
import com.example.lostfound.vo.CommentVO;

import java.util.List;

/**
 * 留言服务接口
 */
public interface CommentService {
    /**
     * 发布留言
     */
    void create(Long userId, CommentCreateDTO dto);

    /**
     * 查询某条信息下的留言
     */
    List<CommentVO> listByItemId(Long itemId);

    /**
     * 删除留言
     */
    void delete(Long userId, Long commentId);
}
