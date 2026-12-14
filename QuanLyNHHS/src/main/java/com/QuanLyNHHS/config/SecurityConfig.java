package com.QuanLyNHHS.config;

import jakarta.servlet.DispatcherType;
import java.nio.charset.StandardCharsets;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.http.HttpMethod;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .authorizeHttpRequests(authorize -> authorize
                        .dispatcherTypeMatchers(DispatcherType.ERROR, DispatcherType.FORWARD).permitAll()
                        .requestMatchers("/login", "/css/**", "/js/**", "/images/**", "/favicon.ico").permitAll()
                        .requestMatchers("/tai-khoan", "/tai-khoan/**", "/nhan-vien", "/nhan-vien/**").hasRole("ADMIN")
                        .requestMatchers("/bao-cao", "/bao-cao/**").hasAnyRole("ADMIN", "KE_TOAN")
                        .requestMatchers(HttpMethod.POST, "/hoa-don/xoa/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/hoa-don", "/hoa-don/chi-tiet/**").hasAnyRole("ADMIN", "KE_TOAN", "THU_NGAN")
                        .requestMatchers("/hoa-don/**").hasAnyRole("ADMIN", "THU_NGAN")
                        .requestMatchers("/phieu-nhap/them", "/phieu-nhap/*/sua", "/phieu-nhap/*/xoa")
                                .hasAnyRole("ADMIN", "QUAN_LY_KHO")
                        .requestMatchers(HttpMethod.GET, "/phieu-nhap", "/phieu-nhap/*").hasAnyRole("ADMIN", "QUAN_LY_KHO", "KE_TOAN")
                        .requestMatchers("/phieu-nhap/**").hasAnyRole("ADMIN", "QUAN_LY_KHO")
                        .requestMatchers("/kho", "/nguyen-lieu", "/nguyen-lieu/**", "/nha-cung-cap", "/nha-cung-cap/**", "/dinh-luong", "/dinh-luong/**")
                                .hasAnyRole("ADMIN", "QUAN_LY_KHO")
                        .requestMatchers(HttpMethod.GET, "/ban-an").hasAnyRole("ADMIN", "THU_NGAN")
                        .requestMatchers("/ban-an/**").hasRole("ADMIN")
                        .requestMatchers("/khach-hang", "/khach-hang/**").hasAnyRole("ADMIN", "THU_NGAN")
                        .requestMatchers(HttpMethod.POST, "/dat-ban/xoa/**").hasRole("ADMIN")
                        .requestMatchers("/dat-ban", "/dat-ban/**").hasAnyRole("ADMIN", "THU_NGAN")
                        .requestMatchers("/mon-an", "/mon-an/**", "/loai-mon", "/loai-mon/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/").hasAnyRole("ADMIN", "QUAN_LY_KHO", "KE_TOAN", "THU_NGAN")
                        .anyRequest().hasRole("ADMIN"))
                .formLogin(form -> form
                        .loginPage("/login")
                        .usernameParameter("tenDangNhap")
                        .passwordParameter("matKhau")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error")
                        .permitAll())
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID"))
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder(12);
        return new PasswordEncoder() {
            @Override
            public String encode(CharSequence rawPassword) {
                return bcrypt.encode(rawPassword);
            }

            @Override
            public boolean matches(CharSequence rawPassword, String encodedPassword) {
                return rawPassword != null
                        && rawPassword.toString().getBytes(StandardCharsets.UTF_8).length <= 72
                        && bcrypt.matches(rawPassword, encodedPassword);
            }

            @Override
            public boolean upgradeEncoding(String encodedPassword) {
                return bcrypt.upgradeEncoding(encodedPassword);
            }
        };
    }
}
