
    package com.QuanLyNHHS.repository;

    import java.math.BigDecimal;
    import java.util.List;

    import org.springframework.data.jpa.repository.JpaRepository;
    import org.springframework.data.jpa.repository.Query;
    import org.springframework.data.repository.query.Param;

    import com.QuanLyNHHS.model.CTHoaDon;
    import com.QuanLyNHHS.model.CTHoaDon.CTHoaDonId;

    public interface CTHoaDonRepository
            extends JpaRepository<CTHoaDon, CTHoaDonId> {
        boolean existsById_MaMon(Long maMon);

        @Query("""
            SELECT c.id.maMon, SUM(c.soLuong)
            FROM CTHoaDon c, HoaDon h
            WHERE c.id.maHd = h.maHd AND h.trangThai = 'Da thanh toan'
            GROUP BY c.id.maMon
            """)
        List<Object[]> tongSoLuongDaBanTheoMon();

        List<CTHoaDon> findById_MaHd(Long maHd);

        List<CTHoaDon> findById_MaMon(Long maMon);

        @Query("""
            SELECT COALESCE(SUM(c.thanhTien), 0)
            FROM CTHoaDon c
            WHERE c.id.maHd = :maHd
            """)
        BigDecimal tinhTongTienTheoHoaDon(
                @Param("maHd") Long maHd);

    @Query("""
        SELECT m.tenMon, SUM(c.soLuong), SUM(c.thanhTien)
        FROM CTHoaDon c, HoaDon h, MonAn m
        WHERE c.id.maHd = h.maHd
        AND c.id.maMon = m.maMon
        AND h.trangThai = :trangThai
        GROUP BY m.maMon, m.tenMon
        ORDER BY SUM(c.soLuong) DESC
        """)
    List<Object[]> thongKeMonBanChay(
            @Param("trangThai") String trangThai);
        @Query("""
            SELECT c.id.maHd, SUM(c.thanhTien)
            FROM CTHoaDon c, HoaDon h
            WHERE c.id.maHd = h.maHd
            AND h.trangThai = :trangThai
            GROUP BY c.id.maHd
            ORDER BY c.id.maHd DESC
            """)
        List<Object[]> thongKeTongTienTheoHoaDon(
                @Param("trangThai") String trangThai);

        long countById_MaHd(Long maHd);

        void deleteById_MaHd(Long maHd);
    }
