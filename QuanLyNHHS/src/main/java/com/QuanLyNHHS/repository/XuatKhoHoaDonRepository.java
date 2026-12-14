package com.QuanLyNHHS.repository;

import com.QuanLyNHHS.model.XuatKhoHoaDon;
import com.QuanLyNHHS.model.XuatKhoHoaDonId;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface XuatKhoHoaDonRepository extends JpaRepository<XuatKhoHoaDon, XuatKhoHoaDonId> {

    @EntityGraph(attributePaths = {"nguyenLieu"})
    List<XuatKhoHoaDon> findById_MaHdOrderById_MaNlAsc(Long maHd);

    boolean existsById_MaHd(Long maHd);

    boolean existsById_MaNl(Long maNl);

    @Query("""
            SELECT x.nguyenLieu.maNl, COALESCE(SUM(x.soLuongXuat), 0)
            FROM XuatKhoHoaDon x
            WHERE x.thoiDiemXuat >= :tuThoiDiem
              AND x.thoiDiemXuat < :denThoiDiem
            GROUP BY x.nguyenLieu.maNl
            """)
    List<Object[]> tongXuatTheoKhoangThoiGian(
            @Param("tuThoiDiem") LocalDateTime tuThoiDiem,
            @Param("denThoiDiem") LocalDateTime denThoiDiem);
}
