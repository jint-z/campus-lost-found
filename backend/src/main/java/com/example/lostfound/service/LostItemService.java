package com.example.lostfound.service;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.dto.LostItemCreateDTO;
import com.example.lostfound.dto.LostItemUpdateDTO;
import com.example.lostfound.vo.LostItemVO;

/**
 * 失物招领信息服务接口
 */
public interface LostItemService {
    /**
     * 发布信息
     */
    void create(Long userId, LostItemCreateDTO dto);

    /**
     * 分页查询
     */
    PageResult<LostItemVO> page(Integer page, Integer pageSize,
                                Integer type, String category,
                                Integer status, String keyword);

    /**
     * 查询详情
     */
    LostItemVO getDetail(Long id);

    /**
     * 修改信息
     */
    void update(Long userId, Long id, LostItemUpdateDTO dto);

    /**
     * 删除信息（逻辑删除）
     */
    void delete(Long userId, Long id);

    /**
     * 标记已完成
     */
    void finish(Long userId, Long id);

    /**
     * 查询我的发布
     */
    PageResult<LostItemVO> myItems(Long userId, Integer page, Integer pageSize);
}
