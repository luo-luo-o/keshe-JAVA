package com.aisec.kb.service;

import com.aisec.kb.common.ErrorCode;
import com.aisec.kb.config.CacheService;
import com.aisec.kb.exception.BusinessException;
import com.aisec.kb.mapper.SysUserMapper;
import com.aisec.kb.model.dto.LoginRequest;
import com.aisec.kb.model.dto.RegisterRequest;
import com.aisec.kb.model.entity.SysUser;
import com.aisec.kb.model.vo.LoginVO;
import com.aisec.kb.model.vo.UserVO;
import com.aisec.kb.security.JwtUtil;
import com.aisec.kb.security.LoginUser;
import com.aisec.kb.security.UserContext;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 用户认证服务：注册、登录、获取当前登录用户信息
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final SysUserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final CacheService cacheService;

    /**
     * 普通用户注册
     */
    public UserVO register(RegisterRequest req) {
        String username = req.getUsername().trim();
        Long count = userMapper.selectCount(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (count != null && count > 0) {
            throw new BusinessException(ErrorCode.CONFLICT, "用户名已存在，请更换其他用户名");
        }

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setNickname(req.getNickname().trim());
        user.setRole("USER");
        user.setStatus(1);
        userMapper.insert(user);

        // 清除后台统计缓存
        cacheService.delete(CacheService.KEY_DASHBOARD_STATS);
        return new UserVO(user.getId(), user.getUsername(), user.getNickname(), user.getRole());
    }

    /**
     * 用户登录并签发 JWT
     */
    public LoginVO login(LoginRequest req) {
        SysUser user = userMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, req.getUsername().trim()));
        if (user == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "用户名或密码错误");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "该账号已被禁用");
        }

        LoginUser loginUser = new LoginUser(user.getId(), user.getUsername(), user.getNickname(), user.getRole());
        String token = jwtUtil.generateToken(loginUser);
        UserVO userVO = new UserVO(user.getId(), user.getUsername(), user.getNickname(), user.getRole());
        return new LoginVO(token, userVO);
    }

    /**
     * 获取当前登录用户信息
     */
    public UserVO currentUser() {
        LoginUser loginUser = UserContext.get();
        if (loginUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED);
        }
        return new UserVO(loginUser.getUserId(), loginUser.getUsername(), loginUser.getNickname(), loginUser.getRole());
    }
}
