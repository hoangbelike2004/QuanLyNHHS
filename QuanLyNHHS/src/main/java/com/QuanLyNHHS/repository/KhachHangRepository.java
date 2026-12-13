package com.QuanLyNHHS.repository;

import com.QuanLyNHHS.model.KhachHang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

/**
 * Repository cho bảng KHACH_HANG
 * Module: Khách hàng & Đặt bàn - Hoàng Việt Đức
 */
@Repository
public interface KhachHangRepository extends JpaRepository<KhachHang, Long> {

    /**
     * Tìm kiếm theo họ tên (không phân biệt hoa thường)
     * @param hoTen họ tên
     * @return danh sách kết quả, có thể rỗng khi không có dữ liệu phù hợp
     */
    List<KhachHang> findByHoTenContainingIgnoreCase(String hoTen);

    /**
     * Tìm theo số điện thoại
     * @param sdt số điện thoại
     * @return danh sách kết quả, có thể rỗng khi không có dữ liệu phù hợp
     */
    List<KhachHang> findBySdt(String sdt);

    Optional<KhachHang> findFirstBySdt(String sdt);
}
