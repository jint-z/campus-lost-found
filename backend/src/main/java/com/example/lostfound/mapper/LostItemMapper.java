package com.example.lostfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.lostfound.entity.LostItem;
import com.example.lostfound.vo.LostItemVO;
import org.apache.ibatis.annotations.Param;

/**
 * 失物招领信息 Mapper
 */
public interface LostItemMapper extends BaseMapper<LostItem> {

    /**
     * 分页查询失物招领信息（带发布者昵称）
     */
    IPage<LostItemVO> selectPageWithUser(Page<LostItemVO> page,
                                          @Param("userId") Long userId,
                                          @Param("type") Integer type,
                                          @Param("category") String category,
                                          @Param("status") Integer status,
                                          @Param("keyword") String keyword);

    /**
     * 根据 ID 查询详情（带发布者昵称）
     */
    LostItemVO selectDetailById(@Param("id") Long id);
}
