package com.smartparkassetmanagementsystem.security;

import com.smartparkassetmanagementsystem.util.JwtUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * JWT认证过滤器
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    public JwtAuthenticationFilter(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String token = getTokenFromRequest(request);

        if (token != null && !jwtUtil.isTokenExpired(token)) {
            try {
                String username = jwtUtil.getUsernameFromToken(token);
                String role = jwtUtil.getRoleFromToken(token);
                Long userId = jwtUtil.getUserIdFromToken(token);
                List<String> permissions = jwtUtil.getPermissionsFromToken(token);

                List<SimpleGrantedAuthority> authorities = new ArrayList<>();
                
                // 添加角色权限
                authorities.add(new SimpleGrantedAuthority("ROLE_" + role));
                
                // 如果是管理员，添加所有权限的授权
                boolean isAdmin = "ADMIN".equalsIgnoreCase(role) || "admin".equalsIgnoreCase(username);
                
                if (isAdmin) {
                    // 管理员拥有所有权限
                    authorities.add(new SimpleGrantedAuthority("*"));
                    authorities.add(new SimpleGrantedAuthority("dashboard:view"));
                    authorities.add(new SimpleGrantedAuthority("asset:list"));
                    authorities.add(new SimpleGrantedAuthority("asset:detail"));
                    authorities.add(new SimpleGrantedAuthority("asset:add"));
                    authorities.add(new SimpleGrantedAuthority("asset:edit"));
                    authorities.add(new SimpleGrantedAuthority("asset:delete"));
                    authorities.add(new SimpleGrantedAuthority("asset:import"));
                    authorities.add(new SimpleGrantedAuthority("asset:export"));
                    authorities.add(new SimpleGrantedAuthority("asset:ledger:view"));
                    // 预约相关权限
                    authorities.add(new SimpleGrantedAuthority("booking:list"));
                    authorities.add(new SimpleGrantedAuthority("booking:add"));
                    authorities.add(new SimpleGrantedAuthority("booking:cancel"));
                    authorities.add(new SimpleGrantedAuthority("booking:calendar"));
                    authorities.add(new SimpleGrantedAuthority("booking:my"));
                    // 申购相关权限
                    authorities.add(new SimpleGrantedAuthority("asset:purchase:list"));
                    authorities.add(new SimpleGrantedAuthority("asset:purchase:detail"));
                    authorities.add(new SimpleGrantedAuthority("asset:purchase:add"));
                    authorities.add(new SimpleGrantedAuthority("asset:purchase:approve"));
                    authorities.add(new SimpleGrantedAuthority("asset:purchase:purchase"));
                    // 领用相关权限
                    authorities.add(new SimpleGrantedAuthority("asset:borrow:list"));
                    authorities.add(new SimpleGrantedAuthority("asset:borrow:detail"));
                    authorities.add(new SimpleGrantedAuthority("asset:borrow:add"));
                    authorities.add(new SimpleGrantedAuthority("asset:borrow:approve"));
                    authorities.add(new SimpleGrantedAuthority("asset:borrow:return"));
                    // 维修相关权限
                    authorities.add(new SimpleGrantedAuthority("asset:repair:list"));
                    authorities.add(new SimpleGrantedAuthority("asset:repair:detail"));
                    authorities.add(new SimpleGrantedAuthority("asset:repair:add"));
                    authorities.add(new SimpleGrantedAuthority("asset:repair:approve"));
                    authorities.add(new SimpleGrantedAuthority("asset:repair:assign"));
                    authorities.add(new SimpleGrantedAuthority("asset:repair:complete"));
                    authorities.add(new SimpleGrantedAuthority("asset:repair:confirm"));
                    // 报废相关权限
                    authorities.add(new SimpleGrantedAuthority("asset:scrap:list"));
                    authorities.add(new SimpleGrantedAuthority("asset:scrap:detail"));
                    authorities.add(new SimpleGrantedAuthority("asset:scrap:add"));
                    authorities.add(new SimpleGrantedAuthority("asset:scrap:approve"));
                    // 分类管理权限
                    authorities.add(new SimpleGrantedAuthority("asset:category"));
                    authorities.add(new SimpleGrantedAuthority("asset:scrap:execute"));
                    // 系统管理权限
                    authorities.add(new SimpleGrantedAuthority("system:user:list"));
                    authorities.add(new SimpleGrantedAuthority("system:user:add"));
                    authorities.add(new SimpleGrantedAuthority("system:user:edit"));
                    authorities.add(new SimpleGrantedAuthority("system:user:delete"));
                    authorities.add(new SimpleGrantedAuthority("system:user:import"));
                    authorities.add(new SimpleGrantedAuthority("system:user:export"));
                    authorities.add(new SimpleGrantedAuthority("system:user:assignRole"));
                    authorities.add(new SimpleGrantedAuthority("system:role:list"));
                    authorities.add(new SimpleGrantedAuthority("system:role:add"));
                    authorities.add(new SimpleGrantedAuthority("system:role:edit"));
                    authorities.add(new SimpleGrantedAuthority("system:role:delete"));
                    authorities.add(new SimpleGrantedAuthority("system:role:assignPermission"));
                    authorities.add(new SimpleGrantedAuthority("system:permission:list"));
                    authorities.add(new SimpleGrantedAuthority("system:permission:add"));
                    authorities.add(new SimpleGrantedAuthority("system:permission:edit"));
                    authorities.add(new SimpleGrantedAuthority("system:permission:delete"));
                    authorities.add(new SimpleGrantedAuthority("system:dept:list"));
                    authorities.add(new SimpleGrantedAuthority("system:dept:add"));
                    authorities.add(new SimpleGrantedAuthority("system:dept:edit"));
                    authorities.add(new SimpleGrantedAuthority("system:dept:delete"));
                    authorities.add(new SimpleGrantedAuthority("system:log:list"));
                    authorities.add(new SimpleGrantedAuthority("system:assistant:view"));
                    authorities.add(new SimpleGrantedAuthority("system:assistant:chat"));
                    authorities.add(new SimpleGrantedAuthority("workflow:approval:view"));
                    authorities.add(new SimpleGrantedAuthority("workflow:approval:handle"));
                    authorities.add(new SimpleGrantedAuthority("hr:employee:list"));
                    authorities.add(new SimpleGrantedAuthority("hr:employee:edit"));
                    authorities.add(new SimpleGrantedAuthority("hr:employee:self"));
                    authorities.add(new SimpleGrantedAuthority("hr:position:list"));
                    authorities.add(new SimpleGrantedAuthority("hr:position:edit"));
                    authorities.add(new SimpleGrantedAuthority("complaint:submit"));
                    authorities.add(new SimpleGrantedAuthority("complaint:list"));
                    authorities.add(new SimpleGrantedAuthority("complaint:handle"));
                    authorities.add(new SimpleGrantedAuthority("promotion:apply"));
                    authorities.add(new SimpleGrantedAuthority("promotion:list"));
                    authorities.add(new SimpleGrantedAuthority("promotion:vote"));
                    authorities.add(new SimpleGrantedAuthority("promotion:detail"));
                } else {
                    // 添加用户的具体权限
                    for (String permission : permissions) {
                        authorities.add(new SimpleGrantedAuthority(permission));
                    }
                }

                UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(username, null, authorities);
                authentication.setDetails(userId);

                SecurityContextHolder.getContext().setAuthentication(authentication);
            } catch (Exception e) {
                logger.error("JWT token验证失败", e);
            }
        }

        filterChain.doFilter(request, response);
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}

