
package com.QuanLyNHHS.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

/**
 * Entity biểu diễn dữ liệu hóa đơn; các annotation JPA ánh xạ thuộc tính sang bảng/cột trong database.
 */
@Entity
@Table(name = "HOA_DON")
public class HoaDon {

    // maHd: mã hóa đơn.
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MA_HD")
    private Long maHd;

    // maBan: mã bàn ăn.
    @Column(name = "MA_BAN", nullable = false)
    private Long maBan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MA_BAN", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "FK_HOA_DON_BAN_AN"))
    private BanAn banAn;

    // maNv: mã nhân viên dạng số trong database.
    @Column(name = "MA_NV", nullable = false)
    private Long maNv;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MA_NV", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "FK_HOA_DON_NHAN_VIEN"))
    private NhanVien nhanVien;

    // maKh: mã khách hàng (có thể null đối với khách vãng lai).
    @Column(name = "MA_KH")
    private Long maKh;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MA_KH", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "FK_HOA_DON_KHACH_HANG"))
    private KhachHang khachHang;

    // maDat: mã đặt bàn liên kết (tùy chọn, duy nhất cho mỗi lượt đặt bàn).
    @Column(name = "MA_DAT", unique = true)
    private Long maDat;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MA_DAT", insertable = false, updatable = false,
            foreignKey = @ForeignKey(name = "FK_HOA_DON_DAT_BAN"))
    private DatBan datBan;

    // ngayLap: ngày lập hóa đơn.
    @Column(name = "NGAY_LAP", nullable = false)
    private LocalDate ngayLap = LocalDate.now();

    // giamGia: số tiền giảm trực tiếp, không phải phần trăm.
    @Column(name = "GIAM_GIA", precision = 12, scale = 2, nullable = false)
    private BigDecimal giamGia = BigDecimal.ZERO;

    // tienCocTru: tiền đặt cọc đã thu trước ở DAT_BAN được khấu trừ khi thu tiền thanh toán.
    @Column(name = "TIEN_COC_TRU", precision = 12, scale = 2, nullable = false)
    private BigDecimal tienCocTru = BigDecimal.ZERO;

    // tongTien: tổng tiền hóa đơn sau giảm giá (doanh thu thuần của hóa đơn).
    @Column(name = "TONG_TIEN", precision = 14, scale = 2, nullable = false)
    private BigDecimal tongTien = BigDecimal.ZERO;

    // trangThai: trạng thái chuẩn CHUA_THANH_TOAN / DA_THANH_TOAN.
    @Column(name = "TRANG_THAI", length = 20, nullable = false)
    private String trangThai = TrangThai.HD_CHUA_THANH_TOAN;

    // thoiDiemThanhToan: thời điểm chốt thanh toán thực tế.
    @Column(name = "THOI_DIEM_THANH_TOAN")
    private LocalDateTime thoiDiemThanhToan;

    // phuongThucTt: phương thức thanh toán TIEN_MAT / CHUYEN_KHOAN / THE.
    @Column(name = "PHUONG_THUC_TT", length = 20)
    private String phuongThucTt;

    // phienBan: khóa lạc quan chống sửa/thanh toán ghi đè giữa nhiều tab (để null trước khi persist để JPA gọi persist và tự khởi tạo 0).
    @Version
    @Column(name = "PHIEN_BAN", nullable = false)
    private Long phienBan;

    /**
     * Constructor rỗng để tạo HoaDon; JPA hoặc cơ chế gán form có thể khởi tạo đối tượng trước khi điền thuộc tính.
     */
    public HoaDon() {}

    /**
     * Đọc mã hóa đơn; không thay đổi dữ liệu.
     * @return giá trị thuộc tính được lấy hoặc giá trị chuyển đổi mô tả ở trên
     */
    public Long getMaHd() { return maHd; }
    /**
     * Gán mã hóa đơn từ tham số vào thuộc tính của đối tượng.
     * @param maHd mã hóa đơn
     */
    public void setMaHd(Long maHd) { this.maHd = maHd; }

    /**
     * Đọc mã bàn ăn; không thay đổi dữ liệu.
     * @return giá trị thuộc tính được lấy hoặc giá trị chuyển đổi mô tả ở trên
     */
    public Long getMaBan() { return maBan; }
    /**
     * Gán mã bàn ăn từ tham số vào thuộc tính của đối tượng.
     * @param maBan mã bàn ăn
     */
    public void setMaBan(Long maBan) { this.maBan = maBan; }

    /**
     * Đọc mã nhân viên dạng số trong database; không thay đổi dữ liệu.
     * @return giá trị thuộc tính được lấy hoặc giá trị chuyển đổi mô tả ở trên
     */
    public Long getMaNv() { return maNv; }
    /**
     * Gán mã nhân viên dạng số trong database từ tham số vào thuộc tính của đối tượng.
     * @param maNv mã nhân viên dạng số trong database
     */
    public void setMaNv(Long maNv) { this.maNv = maNv; }

    /**
     * Đọc mã khách hàng; không thay đổi dữ liệu.
     * @return giá trị thuộc tính được lấy hoặc giá trị chuyển đổi mô tả ở trên
     */
    public Long getMaKh() { return maKh; }
    /**
     * Gán mã khách hàng từ tham số vào thuộc tính của đối tượng.
     * @param maKh mã khách hàng
     */
    public void setMaKh(Long maKh) { this.maKh = maKh; }

    /**
     * Đọc ngày lập hóa đơn; không thay đổi dữ liệu.
     * @return giá trị thuộc tính được lấy hoặc giá trị chuyển đổi mô tả ở trên
     */
    public LocalDate getNgayLap() { return ngayLap; }
    /**
     * Gán ngày lập hóa đơn từ tham số vào thuộc tính của đối tượng.
     * @param ngayLap ngày lập hóa đơn
     */
    public void setNgayLap(LocalDate ngayLap) { this.ngayLap = ngayLap; }

    /**
     * Đọc số tiền giảm trực tiếp, không phải phần trăm; không thay đổi dữ liệu.
     * @return giá trị thuộc tính được lấy hoặc giá trị chuyển đổi mô tả ở trên
     */
    public BigDecimal getGiamGia() { return giamGia; }
    /**
     * Gán số tiền giảm trực tiếp, không phải phần trăm từ tham số vào thuộc tính của đối tượng.
     * @param giamGia số tiền giảm trực tiếp, không phải phần trăm
     */
    public void setGiamGia(BigDecimal giamGia) { this.giamGia = giamGia; }

    /**
     * Đọc tổng tiền của chứng từ; không thay đổi dữ liệu.
     * @return giá trị thuộc tính được lấy hoặc giá trị chuyển đổi mô tả ở trên
     */
    public BigDecimal getTongTien() { return tongTien; }
    /**
     * Gán tổng tiền của chứng từ từ tham số vào thuộc tính của đối tượng.
     * @param tongTien tổng tiền của chứng từ
     */
    public void setTongTien(BigDecimal tongTien) { this.tongTien = tongTien; }

    /**
     * Đọc trạng thái dùng để hiển thị, lọc hoặc kiểm tra điều kiện nghiệp vụ; không thay đổi dữ liệu.
     * @return giá trị thuộc tính được lấy hoặc giá trị chuyển đổi mô tả ở trên
     */
    public String getTrangThai() { return trangThai; }
    /**
     * Gán trạng thái dùng để hiển thị, lọc hoặc kiểm tra điều kiện nghiệp vụ từ tham số vào thuộc tính của đối tượng.
     * @param trangThai trạng thái dùng để hiển thị, lọc hoặc kiểm tra điều kiện nghiệp vụ
     */
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }

    public String getTenTrangThai() { return TrangThai.nhanHoaDon(trangThai); }

    public Long getMaDat() { return maDat; }
    public void setMaDat(Long maDat) { this.maDat = maDat; }

    public BigDecimal getTienCocTru() { return tienCocTru == null ? BigDecimal.ZERO : tienCocTru; }
    public void setTienCocTru(BigDecimal tienCocTru) {
        this.tienCocTru = tienCocTru == null ? BigDecimal.ZERO : tienCocTru;
    }

    public BigDecimal getConPhaiThu() {
        BigDecimal total = tongTien == null ? BigDecimal.ZERO : tongTien;
        BigDecimal deposit = getTienCocTru();
        BigDecimal remaining = total.subtract(deposit);
        return remaining.signum() < 0 ? BigDecimal.ZERO : remaining;
    }

    public LocalDateTime getThoiDiemThanhToan() { return thoiDiemThanhToan; }
    public void setThoiDiemThanhToan(LocalDateTime thoiDiemThanhToan) { this.thoiDiemThanhToan = thoiDiemThanhToan; }

    public String getPhuongThucTt() { return phuongThucTt; }
    public void setPhuongThucTt(String phuongThucTt) { this.phuongThucTt = phuongThucTt; }
    public String getTenPhuongThucTt() { return TrangThai.nhanPhuongThucTt(phuongThucTt); }

    public Long getPhienBan() { return phienBan; }
    public void setPhienBan(Long phienBan) { this.phienBan = phienBan; }
}
