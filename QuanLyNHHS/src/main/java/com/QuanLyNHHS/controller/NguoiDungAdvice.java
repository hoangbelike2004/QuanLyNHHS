package com.QuanLyNHHS.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;
import com.QuanLyNHHS.service.TaiKhoanService;

@ControllerAdvice
public class NguoiDungAdvice {
    @ModelAttribute("laAdmin")
    public boolean laAdmin(Authentication authentication) {
        return coQuyen(authentication, "ROLE_ADMIN");
    }

    @ModelAttribute("laQuanLyKho")
    public boolean laQuanLyKho(Authentication authentication) {
        return coQuyen(authentication, "ROLE_QUAN_LY_KHO") || laAdmin(authentication);
    }

    @ModelAttribute("laKeToan")
    public boolean laKeToan(Authentication authentication) {
        return coQuyen(authentication, "ROLE_KE_TOAN") || laAdmin(authentication);
    }

    @ModelAttribute("laThuNgan")
    public boolean laThuNgan(Authentication authentication) {
        return coQuyen(authentication, "ROLE_THU_NGAN") || laAdmin(authentication);
    }

    private boolean coQuyen(Authentication authentication, String quyen) {
        return authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> quyen.equals(authority.getAuthority()));
    }
    @ModelAttribute("maNvNguoiDung")
    public Long maNvNguoiDung(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof TaiKhoanService.NguoiDung user) {
            return user.getMaNv();
        }
        return null;
    }

    @ModelAttribute("tenNguoiDung")
    public String tenNguoiDung(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof  TaiKhoanService.NguoiDung user) {
            return user.getHoTen();
        }
        return authentication == null ? "" : authentication.getName();
    }
}
