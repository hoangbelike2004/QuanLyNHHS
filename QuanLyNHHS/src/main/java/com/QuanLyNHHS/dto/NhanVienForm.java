package com.QuanLyNHHS.dto;

import com.QuanLyNHHS.model.NhanVien;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

public class NhanVienForm {
    @NotBlank(message = "Nhập họ tên nhân viên.")
    @Size(max = 100, message = "Họ tên tối đa 100 ký tự.")
    private String hoTen;
    @Pattern(regexp = "Nam|Nữ|Khác|", message = "Giới tính không hợp lệ.")
    private String gioiTinh;
    @Size(max = 15, message = "Số điện thoại tối đa 15 ký tự.")
    @Pattern(regexp = "[+0-9 ()-]*", message = "Số điện thoại không hợp lệ.")
    private String sdt;
    @Email(message = "Email không hợp lệ.")
    @Size(max = 100, message = "Email tối đa 100 ký tự.")
    private String email;
    @NotBlank(message = "Nhập chức vụ.")
    @Size(max = 50, message = "Chức vụ tối đa 50 ký tự.")
    private String chucVu;
    @Size(max = 100, message = "Ca làm việc tối đa 100 ký tự.")
    private String caLamViec;
    @DecimalMin(value = "0", message = "Lương không được âm.")
    @Digits(integer = 10, fraction = 2, message = "Lương tối đa 10 chữ số nguyên và 2 chữ số thập phân.")
    private BigDecimal luong;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate ngayVaoLam;
    @NotBlank(message = "Chọn trạng thái.")
    @Pattern(regexp = "Đang làm việc|Nghỉ phép|Đã nghỉ việc", message = "Trạng thái nhân viên không hợp lệ.")
    private String trangThai = "Đang làm việc";

    public static NhanVienForm from(NhanVien entity) {
        NhanVienForm form = new NhanVienForm();
        form.setHoTen(entity.getHoTen());
        form.setGioiTinh(entity.getGioiTinh());
        form.setSdt(entity.getSdt());
        form.setEmail(entity.getEmail());
        form.setChucVu(entity.getChucVu());
        form.setCaLamViec(entity.getCaLamViec());
        form.setLuong(entity.getLuong());
        form.setNgayVaoLam(entity.getNgayVaoLam());
        form.setTrangThai(entity.getTrangThai());
        return form;
    }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String value) { hoTen = value == null ? null : value.strip(); }
    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String value) { gioiTinh = value == null ? null : value.strip(); }
    public String getSdt() { return sdt; }
    public void setSdt(String value) { sdt = value == null ? null : value.strip(); }
    public String getEmail() { return email; }
    public void setEmail(String value) { email = value == null ? null : value.strip(); }
    public String getChucVu() { return chucVu; }
    public void setChucVu(String value) { chucVu = value == null ? null : value.strip(); }
    public String getCaLamViec() { return caLamViec; }
    public void setCaLamViec(String value) { caLamViec = value == null ? null : value.strip(); }
    public BigDecimal getLuong() { return luong; }
    public void setLuong(BigDecimal value) { luong = value; }
    public LocalDate getNgayVaoLam() { return ngayVaoLam; }
    public void setNgayVaoLam(LocalDate value) { ngayVaoLam = value; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String value) { trangThai = value == null ? null : value.strip(); }
}
