package com.example.lostfound.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 认领申请实体
 */
@Data
@TableName("claim")
public class Claim {
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 失物招领信息ID */
    private Long itemId;

    /** 认领用户ID */
    private Long userId;

    /** 认领说明 */
    private String message;

    /** 认领人联系方式 */
    private String contactInfo;

    /** 状态：0待处理，1已通过，2已拒绝 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 逻辑删除 */
    @TableLogic
    private Integer deleted;
}
