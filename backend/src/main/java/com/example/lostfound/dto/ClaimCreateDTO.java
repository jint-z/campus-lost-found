package com.example.lostfound.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 认领申请请求
 */
@Data
public class ClaimCreateDTO {
    @NotNull(message = "信息ID不能为空")
    private Long itemId;

    @NotBlank(message = "请填写认领说明")
    @Size(max = 500, message = "认领说明不能超过500字")
    private String message;

    @Size(max = 100, message = "联系方式不能超过100字")
    private String contactInfo;
}
