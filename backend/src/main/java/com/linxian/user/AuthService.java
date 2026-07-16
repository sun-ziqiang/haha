package com.linxian.user;

import com.linxian.common.BizException;
import com.linxian.common.JwtUtil;
import com.linxian.common.ResultCode;
import com.linxian.user.dto.AuthResult;
import com.linxian.user.dto.LoginRequest;
import com.linxian.user.dto.RegisterRequest;
import com.linxian.user.dto.UserVO;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    private static final Pattern PHONE = Pattern.compile("^1[3-9]\\d{9}$");

    public AuthService(UserRepository userRepository, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public AuthResult register(RegisterRequest req) {
        if (!PHONE.matcher(req.getUsername()).matches()) {
            throw new BizException(ResultCode.PARAM_ERROR, "账号格式非法，请输入正确的手机号");
        }
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new BizException(ResultCode.PARAM_ERROR, "两次密码输入不一致");
        }
        Optional<User> exist = userRepository.findByUsername(req.getUsername());
        if (exist.isPresent()) {
            throw new BizException(ResultCode.CONFLICT, "该账号已注册，请直接登录");
        }
        User user = new User();
        user.setUsername(req.getUsername());
        user.setPassword(encoder.encode(req.getPassword()));
        user.setBalance(BigDecimal.ZERO);
        user = userRepository.save(user);

        String token = jwtUtil.generate(user.getId(), "C");
        return new AuthResult(token, UserVO.from(user));
    }

    public AuthResult login(LoginRequest req) {
        User user = userRepository.findByUsername(req.getUsername())
                .orElseThrow(() -> new BizException(ResultCode.ACCOUNT_PASSWORD_ERROR));
        if (!encoder.matches(req.getPassword(), user.getPassword())) {
            throw new BizException(ResultCode.ACCOUNT_PASSWORD_ERROR);
        }
        String token = jwtUtil.generate(user.getId(), "C");
        return new AuthResult(token, UserVO.from(user));
    }

    public UserVO profile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BizException(ResultCode.NOT_FOUND, "用户不存在"));
        return UserVO.from(user);
    }
}
