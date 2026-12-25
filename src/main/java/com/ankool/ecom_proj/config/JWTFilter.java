package com.ankool.ecom_proj.config;

import com.ankool.ecom_proj.service.CustomUserDetailsService;
import com.ankool.ecom_proj.service.JWTtokenService;
import com.ankool.ecom_proj.service.MyUserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
@Component
public class JWTFilter extends OncePerRequestFilter {

    @Autowired
    private ApplicationContext context;

    @Autowired
    private JWTtokenService JWTtokenService;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
//        Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhbmtvb2wiLCJpYXQiOjE3OTgxMjkyNDEsImV4cCI6MTc5ODEyOTM0OX0.sV2visQbU8rvdYhOWrTqzZzhxGqLSuuJp3EIUoUp_4I
            String authHeader = request.getHeader("Authorization");
            String token=null;
            String username=null;
            if(authHeader !=null && authHeader.startsWith("Bearer ")){
                token=authHeader.substring(7);
                username= JWTtokenService.extractUsername(token);
            }
            if(username!=null && SecurityContextHolder.getContext().getAuthentication()==null){
                UserDetails userDetails =context.getBean(CustomUserDetailsService.class).loadUserByUsername(username);

                if(JWTtokenService.validateToken(token,userDetails)){
                    UsernamePasswordAuthenticationToken auth=
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);

                }

            }filterChain.doFilter(request,response);
    }
}
