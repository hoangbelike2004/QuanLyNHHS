package com.QuanLyNHHS.service;

import com.QuanLyNHHS.model.BanAn;
import com.QuanLyNHHS.model.TrangThai;
import com.QuanLyNHHS.repository.BanAnRepository;
import com.QuanLyNHHS.repository.DatBanRepository;
import com.QuanLyNHHS.repository.HoaDonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Service xử lý nghiệp vụ cho Bàn ăn
 */
@Service
public class BanAnService {

    @Autowired
    private BanAnRepository banAnRepository;

    @Autowired
    private DatBanRepository datBanRepository;

    @Autowired
    private HoaDonRepository hoaDonRepository;

    public List<BanAn> findAll() { return banAnRepository.findAll(); }

    public Optional<BanAn> findById(Long maBan) { return banAnRepository.findById(maBan); }

    @Transactional
    public BanAn save(BanAn banAn) {
        if (banAn.getTenBan() == null || banAn.getTenBan().isBlank()) {
            throw new IllegalArgumentException("Tên bàn không được để trống.");
        }
        banAn.setTenBan(banAn.getTenBan().trim());
        if (banAn.getKhuVuc() != null) {
            String kv = banAn.getKhuVuc().trim();
            banAn.setKhuVuc(kv.isEmpty() ? null : kv);
        }
        if (banAn.getSoCho() == null || banAn.getSoCho() <= 0) {
            throw new IllegalArgumentException("Số chỗ ngồi phải lớn hơn 0.");
        }
        if (banAn.getTrangThai() == null || banAn.getTrangThai().isBlank()) {
            banAn.setTrangThai(TrangThai.BAN_TRONG);
        } else if (!TrangThai.BAN_HOP_LE.contains(banAn.getTrangThai())) {
            throw new IllegalArgumentException("Trạng thái bàn không hợp lệ.");
        }
        if (banAn.getKhuVuc() != null) {
            banAnRepository.findFirstByTenBanIgnoreCaseAndKhuVucIgnoreCase(banAn.getTenBan(), banAn.getKhuVuc())
                    .ifPresent(existing -> {
                        if (banAn.getMaBan() == null || !existing.getMaBan().equals(banAn.getMaBan())) {
                            throw new IllegalArgumentException("Bàn \"" + banAn.getTenBan() + "\" đã tồn tại trong khu vực \"" + banAn.getKhuVuc() + "\".");
                        }
                    });
        }
        return banAnRepository.save(banAn);
    }

    @Transactional
    public void delete(Long maBan) {
        if (!banAnRepository.existsById(maBan)) {
            throw new IllegalArgumentException("Không tìm thấy bàn ăn.");
        }
        if (datBanRepository.existsByBanAn_MaBan(maBan) || hoaDonRepository.existsByMaBan(maBan)) {
            throw new IllegalArgumentException("Bàn ăn đã có lịch sử đặt bàn hoặc hóa đơn, không thể xóa.");
        }
        banAnRepository.deleteById(maBan);
    }

    public boolean existsById(Long maBan) { return banAnRepository.existsById(maBan); }

    public List<BanAn> findByTrangThai(String trangThai) {
        if (trangThai == null || trangThai.trim().isEmpty()) return banAnRepository.findAll();
        return banAnRepository.findByTrangThai(trangThai.trim());
    }

    public List<BanAn> findByKhuVuc(String khuVuc) {
        if (khuVuc == null || khuVuc.trim().isEmpty()) return banAnRepository.findAll();
        return banAnRepository.findByKhuVuc(khuVuc.trim());
    }

    public List<BanAn> findBanTrong() {
        return banAnRepository.findByTrangThai(TrangThai.BAN_TRONG);
    }

    public List<BanAn> findBanCoTheMoHoaDon() {
        return banAnRepository.findByTrangThaiIn(List.of(TrangThai.BAN_TRONG, TrangThai.BAN_DA_DAT));
    }

    @Transactional
    public void capNhatTrangThai(Long maBan, String trangThai) {
        if (!TrangThai.BAN_HOP_LE.contains(trangThai)) {
            throw new IllegalArgumentException("Trạng thái bàn không hợp lệ.");
        }
        banAnRepository.findForUpdate(maBan).ifPresent(ban -> {
            ban.setTrangThai(trangThai);
            banAnRepository.save(ban);
        });
    }
}
