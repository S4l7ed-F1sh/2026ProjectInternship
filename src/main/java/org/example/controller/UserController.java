package org.example.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @PostMapping("/register")
    public ApiResponse<UserDTO> register(@RequestBody UserRegistrationDTO dto) {
        // 注册逻辑
    }

    @GetMapping("/{userId}")
    public ApiResponse<UserDTO> getUser(@PathVariable String userId) {
        // 获取用户信息
    }

    @PutMapping("/{userId}/status")
    public ApiResponse<Void> updateStatus(
            @PathVariable String userId,
            @RequestBody StatusUpdateDTO dto) {
        // 更新状态
    }
}
