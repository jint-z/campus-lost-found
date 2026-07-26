package com.example.lostfound.controller;

import com.example.lostfound.common.Result;
import com.example.lostfound.dto.UserLoginDTO;
import com.example.lostfound.dto.UserRegisterDTO;
import com.example.lostfound.dto.UserUpdateDTO;
import com.example.lostfound.exception.BusinessException;
import com.example.lostfound.service.UserService;
import com.example.lostfound.utils.UserContext;
import com.example.lostfound.vo.LoginVO;
import com.example.lostfound.vo.UserVO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 用户接口
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody UserRegisterDTO dto) {
        userService.register(dto);
        return Result.success("注册成功", null);
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public Result<LoginVO> login(@Valid @RequestBody UserLoginDTO dto) {
        LoginVO vo = userService.login(dto);
        return Result.success("登录成功", vo);
    }

    /**
     * 获取当前用户信息（需要登录）
     */
    @GetMapping("/me")
    public Result<UserVO> getCurrentUser() {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        UserVO vo = userService.getCurrentUser(userId);
        return Result.success(vo);
    }

    /**
     * 修改个人资料（需要登录）
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody UserUpdateDTO dto) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            throw new BusinessException(401, "请先登录");
        }
        userService.updateProfile(userId, dto);
        return Result.success("修改成功", null);
    }
}
