package com.QuanLyNHHS.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.QuanLyNHHS.model.HoaDon;

/**
 * Truy cập dữ liệu hóa đơn bằng Spring Data JPA.
 */
public interface HoaDonRepository extends JpaRepository<HoaDon, Long> {

    boolean existsByMaNv(Long maNv);

    boolean existsByMaBan(Long maBan);

    boolean existsByMaKh(Long maKh);

    boolean existsByMaDat(Long maDat);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT h FROM HoaDon h WHERE h.maHd = :id")
    Optional<HoaDon> findForUpdate(@Param("id") Long id);

    List<HoaDon> findByTrangThai(String trangThai);

    List<HoaDon> findByMaBan(Long maBan);

    boolean existsByMaBanAndTrangThai(Long maBan, String trangThai);

    List<HoaDon> findByMaNv(Long maNv);

    List<HoaDon> findByMaKh(Long maKh);

    Optional<HoaDon> findByMaHdAndTrangThai(Long maHd, String trangThai);

    List<HoaDon> findByNgayLapBetween(LocalDate tuNgay, LocalDate denNgay);

    /**
     * Tính doanh thu theo thời điểm thanh toán thực tế; fallback về ngày lập nếu bản ghi cũ chưa có THOI_DIEM_THANH_TOAN.
     */
    @Query("""
        SELECT COALESCE(SUM(h.tongTien), 0)
        FROM HoaDon h
        WHERE h.trangThai = :trangThai
          AND (
                (h.thoiDiemThanhToan IS NOT NULL AND h.thoiDiemThanhToan >= :tuThoiDiem AND h.thoiDiemThanhToan < :denThoiDiem)
             OR (h.thoiDiemThanhToan IS NULL AND h.ngayLap >= :tuNgay AND h.ngayLap < :denNgay)
          )
        """)
    BigDecimal tinhDoanhThu(
            @Param("trangThai") String trangThai,
            @Param("tuNgay") LocalDate tuNgay,
            @Param("denNgay") LocalDate denNgay,
            @Param("tuThoiDiem") LocalDateTime tuThoiDiem,
            @Param("denThoiDiem") LocalDateTime denThoiDiem);

    long countByTrangThai(String trangThai);

    List<HoaDon> findAllByOrderByNgayLapDesc();

    @Query("""
        SELECT h FROM HoaDon h
        ORDER BY
            CASE WHEN h.trangThai = 'CHUA_THANH_TOAN' THEN 0 ELSE 1 END,
            h.ngayLap DESC,
            h.maHd DESC
        """)
    List<HoaDon> findAllSapXepTheoTrangThai();
}
