package com.QuanLyNHHS.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.QuanLyNHHS.model.TaiKhoan;

public interface TaiKhoanRepository extends JpaRepository<TaiKhoan, Long> {
    Optional<TaiKhoan> findByTenDangNhap(String tenDangNhap);

    boolean existsByMaNv(Long maNv);

    Optional<TaiKhoan> findByMaNv(Long maNv);
}
