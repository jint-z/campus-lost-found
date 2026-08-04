package com.example.lostfound.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.lostfound.entity.Claim;
import com.example.lostfound.vo.ClaimVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 认领申请 Mapper
 */
public interface ClaimMapper extends BaseMapper<Claim> {

    /**
     * 查询某条信息下的认领申请（带认领人昵称和信息标题）
     */
    List<ClaimVO> selectListByItemId(@Param("itemId") Long itemId);

    /**
     * 分页查询我的认领申请
     */
    IPage<ClaimVO> selectPageByUserId(Page<ClaimVO> page, @Param("userId") Long userId);
}
