package com.QuanLyNHHS.repository;

import com.QuanLyNHHS.model.DatBan;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Repository cho bảng DAT_BAN
 */
@Repository
public interface DatBanRepository extends JpaRepository<DatBan, Long> {

    @Override
    @EntityGraph(attributePaths = {"khachHang", "banAn"})
    List<DatBan> findAll();

    @EntityGraph(attributePaths = {"khachHang", "banAn"})
    @Query("SELECT d FROM DatBan d WHERE d.maDat = :id")
    Optional<DatBan> findDetailsById(@Param("id") Long id);

    @EntityGraph(attributePaths = {"khachHang", "banAn"})
    List<DatBan> findByKhachHang_MaKh(Long maKh);

    @EntityGraph(attributePaths = {"khachHang", "banAn"})
    List<DatBan> findByBanAn_MaBan(Long maBan);

    @EntityGraph(attributePaths = {"khachHang", "banAn"})
    List<DatBan> findByTrangThai(String trangThai);

    @EntityGraph(attributePaths = {"khachHang", "banAn"})
    List<DatBan> findByTrangThaiInOrderByThoiGianBatDauAsc(Collection<String> trangThais);

    boolean existsByBanAn_MaBan(Long maBan);

    boolean existsByKhachHang_MaKh(Long maKh);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT d FROM DatBan d WHERE d.maDat = :id")
    Optional<DatBan> findForUpdate(@Param("id") Long id);

    @Query("""
        SELECT COUNT(d) > 0
        FROM DatBan d
        WHERE d.banAn.maBan = :maBan
          AND d.trangThai IN :trangThais
          AND d.thoiGianBatDau < :ketThuc
          AND d.thoiGianKetThuc > :batDau
          AND (:excludeMaDat IS NULL OR d.maDat <> :excludeMaDat)
        """)
    boolean existsOverlapping(
            @Param("maBan") Long maBan,
            @Param("trangThais") Collection<String> trangThais,
            @Param("batDau") LocalDateTime batDau,
            @Param("ketThuc") LocalDateTime ketThuc,
            @Param("excludeMaDat") Long excludeMaDat);

    @Query("""
        SELECT COUNT(d) > 0
        FROM DatBan d
        WHERE d.banAn.maBan = :maBan
          AND d.trangThai IN :trangThais
          AND d.ngayDat = :ngay
        """)
    boolean existsActiveOnDate(
            @Param("maBan") Long maBan,
            @Param("trangThais") Collection<String> trangThais,
            @Param("ngay") LocalDate ngay);
}
