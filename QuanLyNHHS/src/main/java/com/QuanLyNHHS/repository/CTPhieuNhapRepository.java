package com.QuanLyNHHS.repository;

import com.QuanLyNHHS.model.CTPhieuNhap;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CTPhieuNhapRepository
        extends JpaRepository<CTPhieuNhap, com.QuanLyNHHS.model.CTPhieuNhapId> {

    boolean existsByNguyenLieuMaNl(Long maNl);

    @Query("""
            SELECT c.nguyenLieu.maNl, COALESCE(SUM(c.soLuong), 0)
            FROM CTPhieuNhap c
            WHERE c.phieuNhap.ngayNhap >= :tuNgay
              AND c.phieuNhap.ngayNhap <= :denNgay
            GROUP BY c.nguyenLieu.maNl
            """)
    List<Object[]> tongNhapTheoKhoangNgay(
            @Param("tuNgay") LocalDate tuNgay,
            @Param("denNgay") LocalDate denNgay);
}
