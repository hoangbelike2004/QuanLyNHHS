package com.QuanLyNHHS.service;

import com.QuanLyNHHS.dto.NhanVienForm;
import com.QuanLyNHHS.model.NhanVien;
import com.QuanLyNHHS.repository.HoaDonRepository;
import com.QuanLyNHHS.repository.NhanVienRepository;
import com.QuanLyNHHS.repository.PhieuNhapRepository;
import com.QuanLyNHHS.repository.TaiKhoanRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@Transactional(readOnly = true)
public class NhanVienService {
    private final NhanVienRepository repository;
    private final HoaDonRepository hoaDonRepository;
    private final PhieuNhapRepository phieuNhapRepository;
    private final TaiKhoanRepository taiKhoanRepository;

    public NhanVienService(NhanVienRepository repository, HoaDonRepository hoaDonRepository,
                           PhieuNhapRepository phieuNhapRepository) {
        this(repository, hoaDonRepository, phieuNhapRepository, null);
    }

    @Autowired
    public NhanVienService(NhanVienRepository repository, HoaDonRepository hoaDonRepository,
                           PhieuNhapRepository phieuNhapRepository, TaiKhoanRepository taiKhoanRepository) {
        this.repository = repository;
        this.hoaDonRepository = hoaDonRepository;
        this.phieuNhapRepository = phieuNhapRepository;
        this.taiKhoanRepository = taiKhoanRepository;
    }
    public List<NhanVien> findAll() { return repository.findAll(); }
    public NhanVien getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy nhân viên."));
    }
    @Transactional
    public NhanVien save(Long id, @NotNull @Valid NhanVienForm form) {
        NhanVien entity = id == null ? new NhanVien() : getById(id);
        entity.setHoTen(form.getHoTen());
        entity.setGioiTinh(form.getGioiTinh());
        entity.setSdt(form.getSdt());
        entity.setEmail(form.getEmail());
        entity.setChucVu(form.getChucVu());
        entity.setCaLamViec(form.getCaLamViec());
        entity.setLuong(form.getLuong());
        entity.setNgayVaoLam(form.getNgayVaoLam());
        entity.setTrangThai(form.getTrangThai());
        return repository.saveAndFlush(entity);
    }
    @Transactional
    public void delete(Long id) {
        NhanVien entity = getById(id);
        if (hoaDonRepository.existsByMaNv(id)
                || phieuNhapRepository.existsByMaNv(id)
                || (taiKhoanRepository != null && taiKhoanRepository.existsByMaNv(id))) {
            throw new IllegalArgumentException("Nhân viên đã gắn với tài khoản, hóa đơn hoặc phiếu nhập, không thể xóa. Hãy chuyển sang trạng thái Đã nghỉ việc nếu cần.");
        }
        repository.delete(entity);
        repository.flush();
    }
}
