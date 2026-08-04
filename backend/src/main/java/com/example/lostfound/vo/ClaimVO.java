package com.example.lostfound.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 认领申请返回
 */
@Data
public class ClaimVO {
    private Long id;
    private Long itemId;

    /** 信息标题 */
    private String itemTitle;

    private Long userId;

    /** 认领人昵称 */
    private String nickname;

    private String message;
    private String contactInfo;

    /** 状态：0待处理，1已通过，2已拒绝 */
    private Integer status;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
