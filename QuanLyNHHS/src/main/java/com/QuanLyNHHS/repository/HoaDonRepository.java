
package com.QuanLyNHHS.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.QuanLyNHHS.model.HoaDon;

public interface HoaDonRepository extends JpaRepository<HoaDon, Long> {

    boolean existsByMaNv(Long maNv);

    List<HoaDon> findByTrangThai(String trangThai);

    List<HoaDon> findByMaBan(Long maBan);

    boolean existsByMaBanAndTrangThai(Long maBan, String trangThai);

    List<HoaDon> findByMaNv(Long maNv);

    List<HoaDon> findByMaKh(Long maKh);

    Optional<HoaDon> findByMaHdAndTrangThai(
            Long maHd, String trangThai);

    List<HoaDon> findByNgayLapBetween(
            LocalDate tuNgay, LocalDate denNgay);

    @Query("""
        SELECT COALESCE(SUM(h.tongTien), 0)
        FROM HoaDon h
        WHERE h.trangThai = :trangThai
          AND h.ngayLap >= :tuNgay
          AND h.ngayLap < :denNgay
        """)
    BigDecimal tinhDoanhThu(
            @Param("trangThai") String trangThai,
            @Param("tuNgay") LocalDate tuNgay,
            @Param("denNgay") LocalDate denNgay);

    long countByTrangThai(String trangThai);

    List<HoaDon> findAllByOrderByNgayLapDesc();

@Query("""
    SELECT h FROM HoaDon h
    ORDER BY
        CASE WHEN h.trangThai = 'Chua thanh toan' THEN 0 ELSE 1 END,
        h.ngayLap DESC
    """)
List<HoaDon> findAllSapXepTheoTrangThai();
}