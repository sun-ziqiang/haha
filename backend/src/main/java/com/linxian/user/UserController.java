package com.linxian.user;

import com.linxian.common.ApiResponse;
import com.linxian.user.dto.UserVO;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * C 端用户接口（需 JWT，由 AuthInterceptor 注入 userId）。
 */
@RestController
@RequestMapping("/api/c/user")
public class UserController {

    private final AuthService authService;

    public UserController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/profile")
    public ApiResponse<UserVO> profile(@RequestAttribute("userId") Long userId) {
        return ApiResponse.success(authService.profile(userId));
    }
}
