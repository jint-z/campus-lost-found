package com.example.lostfound.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.lostfound.common.PageResult;
import com.example.lostfound.dto.LostItemCreateDTO;
import com.example.lostfound.dto.LostItemUpdateDTO;
import com.example.lostfound.entity.LostItem;
import com.example.lostfound.exception.BusinessException;
import com.example.lostfound.mapper.LostItemMapper;
import com.example.lostfound.service.LostItemService;
import com.example.lostfound.vo.LostItemVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

/**
 * 失物招领信息服务实现
 */
@Service
@RequiredArgsConstructor
public class LostItemServiceImpl implements LostItemService {

    private final LostItemMapper lostItemMapper;

    @Override
    public void create(Long userId, LostItemCreateDTO dto) {
        // 校验 type 只能是 0 或 1
        if (dto.getType() != 0 && dto.getType() != 1) {
            throw new BusinessException("类型只能是0(失物)或1(招领)");
        }

        LostItem item = new LostItem();
        BeanUtils.copyProperties(dto, item);
        item.setUserId(userId);      // userId 从 Token 获取，不由前端传入
        item.setStatus(0);            // 初始状态：待处理
        item.setViewCount(0);         // 初始浏览量：0

        lostItemMapper.insert(item);
    }

    @Override
    public PageResult<LostItemVO> page(Integer page, Integer pageSize,
                                       Integer type, String category,
                                       Integer status, String keyword) {
        Page<LostItemVO> pageParam = new Page<>(page, pageSize);
        IPage<LostItemVO> result = lostItemMapper.selectPageWithUser(
                pageParam, null, type, category, status, keyword);

        return PageResult.of(result.getTotal(), result.getCurrent(),
                result.getSize(), result.getRecords());
    }

    @Override
    public LostItemVO getDetail(Long id) {
        LostItemVO vo = lostItemMapper.selectDetailById(id);
        if (vo == null) {
            throw new BusinessException("信息不存在");
        }
        // 浏览量 +1
        LostItem item = lostItemMapper.selectById(id);
        item.setViewCount(item.getViewCount() + 1);
        lostItemMapper.updateById(item);

        // 返回更新前的 VO（浏览量还没加），或者重新查
        vo.setViewCount(item.getViewCount());
        return vo;
    }

    @Override
    public void update(Long userId, Long id, LostItemUpdateDTO dto) {
        LostItem item = lostItemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException("信息不存在");
        }
        // 权限校验：只能修改自己发布的信息
        if (!item.getUserId().equals(userId)) {
            throw new BusinessException("无权修改他人发布的信息");
        }
        // 只更新非空字段
        if (dto.getType() != null) {
            if (dto.getType() != 0 && dto.getType() != 1) {
                throw new BusinessException("类型只能是0(失物)或1(招领)");
            }
            item.setType(dto.getType());
        }
        if (dto.getTitle() != null) item.setTitle(dto.getTitle());
        if (dto.getDescription() != null) item.setDescription(dto.getDescription());
        if (dto.getCategory() != null) item.setCategory(dto.getCategory());
        if (dto.getLocation() != null) item.setLocation(dto.getLocation());
        if (dto.getEventTime() != null) item.setEventTime(dto.getEventTime());
        if (dto.getContactName() != null) item.setContactName(dto.getContactName());
        if (dto.getContactInfo() != null) item.setContactInfo(dto.getContactInfo());
        if (dto.getImageUrl() != null) item.setImageUrl(dto.getImageUrl());

        lostItemMapper.updateById(item);
    }

    @Override
    public void delete(Long userId, Long id) {
        LostItem item = lostItemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException("信息不存在");
        }
        // 权限校验：只能删除自己发布的信息
        if (!item.getUserId().equals(userId)) {
            throw new BusinessException("无权删除他人发布的信息");
        }
        // 逻辑删除
        lostItemMapper.deleteById(id);
    }

    @Override
    public void finish(Long userId, Long id) {
        LostItem item = lostItemMapper.selectById(id);
        if (item == null) {
            throw new BusinessException("信息不存在");
        }
        // 权限校验：只能操作自己发布的信息
        if (!item.getUserId().equals(userId)) {
            throw new BusinessException("无权操作他人发布的信息");
        }
        item.setStatus(1);
        lostItemMapper.updateById(item);
    }

    @Override
    public PageResult<LostItemVO> myItems(Long userId, Integer page, Integer pageSize) {
        Page<LostItemVO> pageParam = new Page<>(page, pageSize);
        // 直接通过 SQL 过滤 userId，而不是查全部数据再内存过滤
        IPage<LostItemVO> result = lostItemMapper.selectPageWithUser(
                pageParam, userId, null, null, null, null);

        return PageResult.of(result.getTotal(), result.getCurrent(),
                result.getSize(), result.getRecords());
    }
}
