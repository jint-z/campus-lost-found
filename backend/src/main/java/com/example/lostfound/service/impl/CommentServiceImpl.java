package com.example.lostfound.service.impl;

import com.example.lostfound.dto.CommentCreateDTO;
import com.example.lostfound.entity.Comment;
import com.example.lostfound.entity.LostItem;
import com.example.lostfound.exception.BusinessException;
import com.example.lostfound.mapper.CommentMapper;
import com.example.lostfound.mapper.LostItemMapper;
import com.example.lostfound.service.CommentService;
import com.example.lostfound.vo.CommentVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 留言服务实现
 */
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final LostItemMapper lostItemMapper;

    @Override
    public void create(Long userId, CommentCreateDTO dto) {
        // 1. 校验 itemId 是否存在
        LostItem item = lostItemMapper.selectById(dto.getItemId());
        if (item == null) {
            throw new BusinessException("该信息不存在");
        }

        // 2. 构建留言
        Comment comment = new Comment();
        comment.setItemId(dto.getItemId());
        comment.setUserId(userId);
        comment.setContent(dto.getContent());

        commentMapper.insert(comment);
    }

    @Override
    public List<CommentVO> listByItemId(Long itemId) {
        return commentMapper.selectListByItemId(itemId);
    }

    @Override
    public void delete(Long userId, Long commentId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException("留言不存在");
        }

        // 权限判断：留言发布者可以删除
        if (comment.getUserId().equals(userId)) {
            commentMapper.deleteById(commentId);
            return;
        }

        // 权限判断：对应信息发布者也可以删除
        LostItem item = lostItemMapper.selectById(comment.getItemId());
        if (item != null && item.getUserId().equals(userId)) {
            commentMapper.deleteById(commentId);
            return;
        }

        throw new BusinessException("无权删除该留言");
    }
}
