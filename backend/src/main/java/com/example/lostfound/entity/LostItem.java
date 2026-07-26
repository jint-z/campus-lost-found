package com.example.lostfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 失物招领信息实体
 */
@Data
@TableName("lost_item")
public class LostItem {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 发布者用户ID */
    private Long userId;

    /** 类型：0失物，1招领 */
    private Integer type;

    /** 标题 */
    private String title;

    /** 详细描述 */
    private String description;

    /** 物品分类 */
    private String category;

    /** 丢失或拾取地点 */
    private String location;

    /** 丢失或拾取时间 */
    private LocalDateTime eventTime;

    /** 联系人姓名 */
    private String contactName;

    /** 联系方式 */
    private String contactInfo;

    /** 图片URL */
    private String imageUrl;

    /** 状态：0待处理，1已完成 */
    private Integer status;

    /** 浏览次数 */
    private Integer viewCount;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;
}
