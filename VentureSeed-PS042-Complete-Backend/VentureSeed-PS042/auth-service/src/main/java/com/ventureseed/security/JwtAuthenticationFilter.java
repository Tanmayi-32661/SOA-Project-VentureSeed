package com.ventureseed.security;

import io.jsonwebtoken.Claims;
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
import java.util.List;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    public JwtAuthenticationFilter(JwtService jwt){this.jwt=jwt;}

    @Override protected boolean shouldNotFilter(HttpServletRequest request){
        String path=request.getServletPath();
        return path.equals("/auth/register")||path.equals("/auth/login")||path.equals("/actuator/health");
    }
    @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain) throws ServletException, IOException {
        String header=request.getHeader("Authorization");
        final Claims claims;
        try {
            if(header==null||!header.startsWith("Bearer ")) throw new IllegalArgumentException("Missing bearer token");
            claims=jwt.parse(header.substring(7));
        } catch(Exception e) {
            SecurityContextHolder.clearContext(); response.sendError(HttpServletResponse.SC_UNAUTHORIZED,"Invalid or missing bearer token");
            return;
        }
        String role=claims.get("role",String.class);
        var authentication=new UsernamePasswordAuthenticationToken(claims.getSubject(),null,List.of(new SimpleGrantedAuthority("ROLE_"+role)));
        SecurityContextHolder.getContext().setAuthentication(authentication);
        chain.doFilter(request,response);
    }
}
