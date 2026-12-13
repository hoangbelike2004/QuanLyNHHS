package com.QuanLyNHHS.repository;

import com.QuanLyNHHS.model.KhachHang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface KhachHangRepository extends JpaRepository<KhachHang, Long> {

    List<KhachHang> findByHoTenContainingIgnoreCase(String hoTen);

    List<KhachHang> findBySdt(String sdt);

    Optional<KhachHang> findFirstBySdt(String sdt);
}
