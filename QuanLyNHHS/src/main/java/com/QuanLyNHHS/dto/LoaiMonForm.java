package com.QuanLyNHHS.dto;

import com.QuanLyNHHS.model.LoaiMon;
import jakarta.validation.constraints.*;

public class LoaiMonForm {
    @NotBlank(message = "Nhập tên loại món.")
    @Size(max = 100, message = "Tên loại món tối đa 100 ký tự.")
    private String tenLoai;
    @Size(max = 255, message = "Mô tả tối đa 255 ký tự.")
    private String moTa;
    @NotBlank(message = "Chọn trạng thái.")
    @Pattern(regexp = "HOAT_DONG|TAM_DUNG", message = "Trạng thái loại món không hợp lệ.")
    private String trangThai = "HOAT_DONG";

    public static LoaiMonForm from(LoaiMon entity) {
        LoaiMonForm form = new LoaiMonForm();
        form.setTenLoai(entity.getTenLoai());
        form.setMoTa(entity.getMoTa());
        form.setTrangThai(entity.getTrangThai());
        return form;
    }
    public String getTenLoai() { return tenLoai; }
    public void setTenLoai(String value) { tenLoai = value == null ? null : value.strip(); }
    public String getMoTa() { return moTa; }
    public void setMoTa(String value) { moTa = value == null ? null : value.strip(); }
    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String value) { trangThai = value == null ? null : value.strip(); }
}
