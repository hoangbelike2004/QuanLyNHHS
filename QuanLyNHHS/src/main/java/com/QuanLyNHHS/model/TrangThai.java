package com.QuanLyNHHS.model;

import java.util.Set;

/**
 * Chuẩn hóa toàn bộ mã trạng thái và phương thức thanh toán dạng UPPER_SNAKE_CASE trong DB
 * cùng ánh xạ sang nhãn tiếng Việt hiển thị trên giao diện.
 */
public final class TrangThai {

    private TrangThai() {}

    // BAN_AN
    public static final String BAN_TRONG = "TRONG";
    public static final String BAN_DA_DAT = "DA_DAT";
    public static final String BAN_DANG_DUNG = "DANG_DUNG";
    public static final Set<String> BAN_HOP_LE = Set.of(BAN_TRONG, BAN_DA_DAT, BAN_DANG_DUNG);

    // DAT_BAN
    public static final String DAT_BAN_CHO_XAC_NHAN = "CHO_XAC_NHAN";
    public static final String DAT_BAN_DA_XAC_NHAN = "DA_XAC_NHAN";
    public static final String DAT_BAN_DA_HUY = "DA_HUY";
    public static final String DAT_BAN_HOAN_THANH = "HOAN_THANH";
    public static final Set<String> DAT_BAN_HOP_LE = Set.of(
            DAT_BAN_CHO_XAC_NHAN, DAT_BAN_DA_XAC_NHAN, DAT_BAN_DA_HUY, DAT_BAN_HOAN_THANH);
    public static final Set<String> DAT_BAN_DANG_HIEU_LUC = Set.of(
            DAT_BAN_CHO_XAC_NHAN, DAT_BAN_DA_XAC_NHAN);

    // LOAI_MON
    public static final String LOAI_MON_HOAT_DONG = "HOAT_DONG";
    public static final String LOAI_MON_TAM_DUNG = "TAM_DUNG";

    // MON_AN
    public static final String MON_DANG_PHUC_VU = "DANG_PHUC_VU";
    public static final String MON_TAM_HET = "TAM_HET";

    // NHAN_VIEN
    public static final String NV_DANG_LAM_VIEC = "DANG_LAM_VIEC";
    public static final String NV_NGHI_PHEP = "NGHI_PHEP";
    public static final String NV_DA_NGHI_VIEC = "DA_NGHI_VIEC";

    // HOA_DON
    public static final String HD_CHUA_THANH_TOAN = "CHUA_THANH_TOAN";
    public static final String HD_DA_THANH_TOAN = "DA_THANH_TOAN";

    // PHUONG_THUC_TT
    public static final String TT_TIEN_MAT = "TIEN_MAT";
    public static final String TT_CHUYEN_KHOAN = "CHUYEN_KHOAN";
    public static final String TT_THE = "THE";
    public static final Set<String> PHUONG_THUC_TT_HOP_LE = Set.of(TT_TIEN_MAT, TT_CHUYEN_KHOAN, TT_THE);

    // NGUYEN_LIEU
    public static final String NL_HOAT_DONG = "HOAT_DONG";
    public static final String NL_NGUNG_SU_DUNG = "NGUNG_SU_DUNG";

    // TAI_KHOAN
    public static final String TK_HOAT_DONG = "HOAT_DONG";
    public static final String TK_KHOA = "KHOA";
    public static final Set<String> TK_HOP_LE = Set.of(TK_HOAT_DONG, TK_KHOA);

    public static String nhanBanAn(String code) {
        if (code == null) return null;
        return switch (code) {
            case BAN_TRONG -> "Trống";
            case BAN_DA_DAT -> "Đã đặt";
            case BAN_DANG_DUNG -> "Đang dùng";
            default -> code;
        };
    }

    public static String nhanDatBan(String code) {
        if (code == null) return null;
        return switch (code) {
            case DAT_BAN_CHO_XAC_NHAN -> "Chờ xác nhận";
            case DAT_BAN_DA_XAC_NHAN -> "Đã xác nhận";
            case DAT_BAN_DA_HUY -> "Đã hủy";
            case DAT_BAN_HOAN_THANH -> "Hoàn thành";
            default -> code;
        };
    }

    public static String nhanLoaiMon(String code) {
        if (code == null) return null;
        return switch (code) {
            case LOAI_MON_HOAT_DONG -> "Hoạt động";
            case LOAI_MON_TAM_DUNG -> "Tạm dừng";
            default -> code;
        };
    }

    public static String nhanMonAn(String code) {
        if (code == null) return null;
        return switch (code) {
            case MON_DANG_PHUC_VU -> "Đang phục vụ";
            case MON_TAM_HET -> "Tạm hết";
            default -> code;
        };
    }

    public static String nhanNhanVien(String code) {
        if (code == null) return null;
        return switch (code) {
            case NV_DANG_LAM_VIEC -> "Đang làm việc";
            case NV_NGHI_PHEP -> "Nghỉ phép";
            case NV_DA_NGHI_VIEC -> "Đã nghỉ việc";
            default -> code;
        };
    }

    public static String nhanHoaDon(String code) {
        if (code == null) return null;
        return switch (code) {
            case HD_CHUA_THANH_TOAN -> "Chưa thanh toán";
            case HD_DA_THANH_TOAN -> "Đã thanh toán";
            default -> code;
        };
    }

    public static String nhanPhuongThucTt(String code) {
        if (code == null) return "—";
        return switch (code) {
            case TT_TIEN_MAT -> "Tiền mặt";
            case TT_CHUYEN_KHOAN -> "Chuyển khoản";
            case TT_THE -> "Thẻ";
            default -> code;
        };
    }

    public static String nhanTaiKhoan(String code) {
        if (code == null) return "Hoạt động";
        return switch (code) {
            case TK_HOAT_DONG -> "Hoạt động";
            case TK_KHOA -> "Đã khóa";
            default -> code;
        };
    }
}
