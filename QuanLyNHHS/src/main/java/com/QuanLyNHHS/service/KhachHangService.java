package com.QuanLyNHHS.service;

import com.QuanLyNHHS.model.KhachHang;
import com.QuanLyNHHS.repository.DatBanRepository;
import com.QuanLyNHHS.repository.HoaDonRepository;
import com.QuanLyNHHS.repository.KhachHangRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

/**
 * Service xử lý nghiệp vụ cho Khách hàng
 */
@Service
public class KhachHangService {

    @Autowired
    private KhachHangRepository khachHangRepository;

    @Autowired
    private DatBanRepository datBanRepository;

    @Autowired
    private HoaDonRepository hoaDonRepository;

    public List<KhachHang> findAll() {
        return khachHangRepository.findAll();
    }

    public Optional<KhachHang> findById(Long maKh) {
        return khachHangRepository.findById(maKh);
    }

    @Transactional
    public KhachHang save(KhachHang kh) {
        if (kh.getHoTen() == null || kh.getHoTen().isBlank()) {
            throw new IllegalArgumentException("Họ tên khách hàng không được để trống.");
        }
        kh.setHoTen(kh.getHoTen().trim());
        if (kh.getSdt() != null) {
            String sdt = kh.getSdt().trim();
            kh.setSdt(sdt.isEmpty() ? null : sdt);
        }
        if (kh.getEmail() != null) {
            String email = kh.getEmail().trim();
            kh.setEmail(email.isEmpty() ? null : email);
        }
        if (kh.getDiemTichLuy() == null) {
            kh.setDiemTichLuy(0);
        } else if (kh.getDiemTichLuy() < 0) {
            throw new IllegalArgumentException("Điểm tích lũy không được âm.");
        }
        if (kh.getSdt() != null) {
            khachHangRepository.findFirstBySdt(kh.getSdt()).ifPresent(existing -> {
                if (kh.getMaKh() == null || !existing.getMaKh().equals(kh.getMaKh())) {
                    throw new IllegalArgumentException("Số điện thoại \"" + kh.getSdt() + "\" đã thuộc khách hàng khác.");
                }
            });
        }
        return khachHangRepository.save(kh);
    }

    @Transactional
    public void delete(Long maKh) {
        if (!khachHangRepository.existsById(maKh)) {
            throw new IllegalArgumentException("Không tìm thấy khách hàng.");
        }
        if (datBanRepository.existsByKhachHang_MaKh(maKh) || hoaDonRepository.existsByMaKh(maKh)) {
            throw new IllegalArgumentException("Khách hàng đã có lịch sử đặt bàn hoặc hóa đơn, không thể xóa.");
        }
        khachHangRepository.deleteById(maKh);
    }

    public List<KhachHang> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) return khachHangRepository.findAll();
        return khachHangRepository.findByHoTenContainingIgnoreCase(keyword.trim());
    }

    public boolean existsById(Long maKh) {
        return khachHangRepository.existsById(maKh);
    }
}
