package com.QuanLyNHHS.dto;

import com.QuanLyNHHS.model.MonAn;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class MonAnForm {
    @NotNull(message = "Chọn loại món.")
    @Positive(message = "Mã loại món không hợp lệ.")
    private Long maLoai;
    @NotBlank(message = "Nhập tên món.")
    @Size(max = 150, message = "Tên món tối đa 150 ký tự.")
    private String tenMon;
    @NotBlank(message = "Nhập đơn vị tính.")
    @Size(max = 20, message = "Đơn vị tính tối đa 20 ký tự.")
    private String donVi;
    @NotNull(message = "Nhập đơn giá.")
    @DecimalMin(value = "0", message = "Đơn giá không được âm.")
    @Digits(integer = 10, fraction = 2, message = "Đơn giá tối đa 10 chữ số nguyên và 2 chữ số thập phân.")
    private BigDecimal donGia;
    @NotBlank(message = "Chọn trạng thái.")
    @Pattern(regexp = "DANG_PHUC_VU|TAM_HET", message = "Trạng thái món không hợp lệ.")
    private String trangThai = "DANG_PHUC_VU";
    @Size(max = 1000, message = "Đường dẫn ảnh tối đa 1000 ký tự.")
    @Pattern(regexp = "(?:(?:https?://|/images/)[^\\s]+)?", message = "Đường dẫn ảnh phải bắt đầu bằng http://, https:// hoặc /images/.")
    private String hinhAnh;
    @Size(max = 1000, message = "Mô tả tối đa 1000 ký tự.")
    private String moTa;

    public static MonAnForm from(MonAn entity) {
        MonAnForm form = new MonAnForm();
        form.setMaLoai(entity.getMaLoai());
        form.setTenMon(entity.getTenMon());
        form.setDonVi(entity.getDonVi());
        form.setDonGia(entity.getDonGia());
        form.setTrangThai(entity.getTrangThai());
        form.setHinhAnh(entity.getHinhAnh());
        form.setMoTa(entity.getMoTa());
        return form;
    }
    public Long getMaLoai() { return maLoai; }
    public void setMaLoai(Long value) { maLoai = value; }
    public String getTenMon() { return tenMon; }
    public void setTenMon(String value) { tenMon = value == null ? null : value.strip(); }
    public String getDonVi() { return donVi; }
    public void setDonVi(String value) { donVi = value == null ? null : value.strip(); }
    public BigDecimal getDonGia() { return donGia; }
    public void setDonGia(BigDecimal value) { donGia = value; }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String value) { trangThai = value == null ? null : value.strip(); }
    public String getHinhAnh() { return hinhAnh; }
    public void setHinhAnh(String value) { hinhAnh = value == null ? null : value.strip(); }
    public String getMoTa() { return moTa; }
    public void setMoTa(String value) { moTa = value == null ? null : value.strip(); }
}
