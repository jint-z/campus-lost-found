package com.example.lostfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.lostfound.entity.Comment;
import com.example.lostfound.vo.CommentVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 留言 Mapper
 */
public interface CommentMapper extends BaseMapper<Comment> {

    /**
     * 查询某条信息下的留言列表（带用户昵称）
     */
    List<CommentVO> selectListByItemId(@Param("itemId") Long itemId);
}
