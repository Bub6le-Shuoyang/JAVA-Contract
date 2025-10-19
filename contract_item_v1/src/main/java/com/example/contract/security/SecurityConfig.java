package com.example.contract.security;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import com.example.contract.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;


@Configuration
public class SecurityConfig extends WebSecurityConfigurerAdapter {
    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;

    public SecurityConfig(JwtUtils jwtUtils, UserDetailsService userDetailsService) {
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
    }

    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }


    @Override
    public void configure(WebSecurity web) {
        web.ignoring().antMatchers(
                "/login.html",
                "/register.html",
                "/dashboard.html",
                "/controller.html",
                "/contract-list.html",
                "/review.html",
                "/signed.html",
                "/approval.html",
                "/contract-detail.html",
                "/contract-edit.html",
                "/static/**",
                "/**/*.js",
                "/**/*.css",
                "/**/*.html",
                "/uploads/**"
        );
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                // 禁用CSRF和开启CORS
                .csrf().disable()
                .cors().and()

                // 会话管理设置为无状态
                .sessionManagement()
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()

                // 授权配置
                .authorizeRequests()
                // 公开访问的端点
                .antMatchers(
                        "/",
                        "/index.html",
                        "/auth/**",
                        "/error"
                ).permitAll()

                .antMatchers("/admin/users/countersigners").authenticated()
                .antMatchers("/admin/users").authenticated()
                // 其他/admin/下的接口仍需要ADMIN权限
                .antMatchers("/admin/**").hasRole("ADMIN")

                // 其他业务接口只需要认证即可
                .antMatchers(
                        "/contract/**",
                        "/process/**"
                ).authenticated()
                // 其他所有未明确指定的请求都需要认证
                .anyRequest().authenticated()
                .and()

                // 添加JWT过滤器
                .addFilterBefore(new JwtFilter(jwtUtils), UsernamePasswordAuthenticationFilter.class)

                // 禁用默认的表单登录和HTTP Basic认证
                .formLogin().disable()
                .httpBasic().disable()

                // 异常处理
                .exceptionHandling()
                .authenticationEntryPoint((request, response, authException) ->
                        response.sendError(401, "Unauthorized"))
                .accessDeniedHandler((request, response, accessDeniedException) ->
                        response.sendError(403, "Forbidden"));
    }
}