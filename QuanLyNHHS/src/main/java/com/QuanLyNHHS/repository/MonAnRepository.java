package com.QuanLyNHHS.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

import com.QuanLyNHHS.model.MonAn;

public interface MonAnRepository extends JpaRepository<MonAn, Long> {
    boolean existsByLoaiMon_MaLoai(Long maLoai);

    @Query("SELECT m.loaiMon.maLoai, COUNT(m) FROM MonAn m GROUP BY m.loaiMon.maLoai")
    List<Object[]> demMonTheoLoai();
}
