package com.example.lostfound.service;

import com.example.lostfound.common.PageResult;
import com.example.lostfound.dto.ClaimCreateDTO;
import com.example.lostfound.vo.ClaimVO;

import java.util.List;

/**
 * 认领申请服务接口
 */
public interface ClaimService {

    /**
     * 提交认领申请
     */
    void create(Long userId, ClaimCreateDTO dto);

    /**
     * 查询某条信息下的认领申请（仅发布者可查看）
     */
    List<ClaimVO> listByItemId(Long userId, Long itemId);

    /**
     * 分页查询我的认领申请
     */
    PageResult<ClaimVO> myClaims(Long userId, Integer page, Integer pageSize);

    /**
     * 通过认领（同时将信息标记为已完成，其余待处理申请自动拒绝）
     */
    void approve(Long userId, Long claimId);

    /**
     * 拒绝认领
     */
    void reject(Long userId, Long claimId);

    /**
     * 撤销自己的认领申请
     */
    void cancel(Long userId, Long claimId);
}
