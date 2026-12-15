package com.aisec.kb.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 当前登录用户的上下文信息
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser {

    private Long userId;
    private String username;
    private String nickname;
    private String role;

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(this.role);
    }
}
