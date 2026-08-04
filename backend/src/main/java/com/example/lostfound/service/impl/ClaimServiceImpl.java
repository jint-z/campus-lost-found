package com.example.lostfound.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.lostfound.common.PageResult;
import com.example.lostfound.dto.ClaimCreateDTO;
import com.example.lostfound.entity.Claim;
import com.example.lostfound.entity.LostItem;
import com.example.lostfound.exception.BusinessException;
import com.example.lostfound.mapper.ClaimMapper;
import com.example.lostfound.mapper.LostItemMapper;
import com.example.lostfound.service.ClaimService;
import com.example.lostfound.vo.ClaimVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 认领申请服务实现
 */
@Service
@RequiredArgsConstructor
public class ClaimServiceImpl implements ClaimService {

    private final ClaimMapper claimMapper;
    private final LostItemMapper lostItemMapper;

    @Override
    public void create(Long userId, ClaimCreateDTO dto) {
        LostItem item = lostItemMapper.selectById(dto.getItemId());
        if (item == null) {
            throw new BusinessException("信息不存在");
        }
        if (item.getStatus() == 1) {
            throw new BusinessException("该信息已完成，无法申请认领");
        }
        if (item.getUserId().equals(userId)) {
            throw new BusinessException("不能认领自己发布的信息");
        }

        // 同一用户对同一信息只能有一条待处理申请
        LambdaQueryWrapper<Claim> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Claim::getItemId, dto.getItemId())
                .eq(Claim::getUserId, userId)
                .eq(Claim::getStatus, 0);
        if (claimMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("已提交过认领申请，请等待发布者处理");
        }

        Claim claim = new Claim();
        claim.setItemId(dto.getItemId());
        claim.setUserId(userId);
        claim.setMessage(dto.getMessage());
        claim.setContactInfo(dto.getContactInfo());
        claim.setStatus(0);
        claimMapper.insert(claim);
    }

    @Override
    public List<ClaimVO> listByItemId(Long userId, Long itemId) {
        LostItem item = lostItemMapper.selectById(itemId);
        if (item == null) {
            throw new BusinessException("信息不存在");
        }
        if (!item.getUserId().equals(userId)) {
            throw new BusinessException("无权查看认领申请");
        }
        return claimMapper.selectListByItemId(itemId);
    }

    @Override
    public PageResult<ClaimVO> myClaims(Long userId, Integer page, Integer pageSize) {
        Page<ClaimVO> pageParam = new Page<>(page, pageSize);
        IPage<ClaimVO> result = claimMapper.selectPageByUserId(pageParam, userId);
        return PageResult.of(result.getTotal(), result.getCurrent(),
                result.getSize(), result.getRecords());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long userId, Long claimId) {
        Claim claim = getClaimOwnedByItemOwner(userId, claimId);
        if (claim.getStatus() != 0) {
            throw new BusinessException("该申请已处理");
        }

        // 通过当前申请
        claim.setStatus(1);
        claimMapper.updateById(claim);

        // 信息标记为已完成
        LostItem item = lostItemMapper.selectById(claim.getItemId());
        if (item == null) {
            throw new BusinessException("信息不存在");
        }
        item.setStatus(1);
        lostItemMapper.updateById(item);

        // 其余待处理申请自动拒绝
        LambdaQueryWrapper<Claim> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Claim::getItemId, claim.getItemId())
                .eq(Claim::getStatus, 0)
                .ne(Claim::getId, claimId);
        List<Claim> others = claimMapper.selectList(wrapper);
        for (Claim other : others) {
            other.setStatus(2);
            claimMapper.updateById(other);
        }
    }

    @Override
    public void reject(Long userId, Long claimId) {
        Claim claim = getClaimOwnedByItemOwner(userId, claimId);
        if (claim.getStatus() != 0) {
            throw new BusinessException("该申请已处理");
        }
        claim.setStatus(2);
        claimMapper.updateById(claim);
    }

    @Override
    public void cancel(Long userId, Long claimId) {
        Claim claim = claimMapper.selectById(claimId);
        if (claim == null) {
            throw new BusinessException("认领申请不存在");
        }
        if (!claim.getUserId().equals(userId)) {
            throw new BusinessException("无权撤销该申请");
        }
        if (claim.getStatus() != 0) {
            throw new BusinessException("该申请已处理，无法撤销");
        }
        // 逻辑删除
        claimMapper.deleteById(claimId);
    }

    /**
     * 校验当前用户是该申请对应信息的发布者，并返回申请
     */
    private Claim getClaimOwnedByItemOwner(Long userId, Long claimId) {
        Claim claim = claimMapper.selectById(claimId);
        if (claim == null) {
            throw new BusinessException("认领申请不存在");
        }
        LostItem item = lostItemMapper.selectById(claim.getItemId());
        if (item == null) {
            throw new BusinessException("信息不存在");
        }
        if (!item.getUserId().equals(userId)) {
            throw new BusinessException("无权处理该申请");
        }
        return claim;
    }
}
