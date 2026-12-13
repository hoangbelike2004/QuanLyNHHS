package com.QuanLyNHHS.service;

import com.QuanLyNHHS.dto.MonAnForm;
import com.QuanLyNHHS.model.LoaiMon;
import com.QuanLyNHHS.model.MonAn;
import com.QuanLyNHHS.repository.CTHoaDonRepository;
import com.QuanLyNHHS.repository.DinhLuongMonRepository;
import com.QuanLyNHHS.repository.LoaiMonRepository;
import com.QuanLyNHHS.repository.MonAnRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@Transactional(readOnly = true)
public class MonAnService {
    private final MonAnRepository repository;
    private final LoaiMonRepository loaiMonRepository;
    private final CTHoaDonRepository ctHoaDonRepository;
    private final DinhLuongMonRepository dinhLuongMonRepository;

    public MonAnService(MonAnRepository repository, LoaiMonRepository loaiMonRepository,
                        CTHoaDonRepository ctHoaDonRepository) {
        this(repository, loaiMonRepository, ctHoaDonRepository, null);
    }

    @Autowired
    public MonAnService(MonAnRepository repository, LoaiMonRepository loaiMonRepository,
                        CTHoaDonRepository ctHoaDonRepository,
                        DinhLuongMonRepository dinhLuongMonRepository) {
        this.repository = repository;
        this.loaiMonRepository = loaiMonRepository;
        this.ctHoaDonRepository = ctHoaDonRepository;
        this.dinhLuongMonRepository = dinhLuongMonRepository;
    }

    public List<MonAn> findAll() { return repository.findAll(); }

    public MonAn getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy món ăn."));
    }

    public Map<Long, BigDecimal> tongSoLuongDaBan() {
        return ctHoaDonRepository.tongSoLuongDaBanTheoMon().stream()
                .collect(Collectors.toMap(row -> (Long) row[0], row -> (BigDecimal) row[1]));
    }

    @Transactional
    public MonAn save(Long id, @NotNull @Valid MonAnForm form) {
        MonAn entity = id == null ? new MonAn() : getById(id);
        LoaiMon loaiMon = loaiMonRepository.findById(form.getMaLoai())
                .orElseThrow(() -> new IllegalArgumentException("Loại món đã bị xóa hoặc không tồn tại. Hãy chọn lại."));
        entity.setLoaiMon(loaiMon);
        entity.setTenMon(form.getTenMon());
        entity.setDonVi(form.getDonVi());
        entity.setDonGia(form.getDonGia());
        entity.setTrangThai(form.getTrangThai());
        entity.setHinhAnh(form.getHinhAnh());
        entity.setMoTa(form.getMoTa());
        return repository.saveAndFlush(entity);
    }

    @Transactional
    public void delete(Long id) {
        MonAn entity = getById(id);
        if (ctHoaDonRepository.existsById_MaMon(id)) {
            throw new IllegalArgumentException("Món đã có trong hóa đơn, không thể xóa. Bạn có thể đổi trạng thái thành Tạm hết.");
        }
        if (dinhLuongMonRepository != null && dinhLuongMonRepository.existsById_MaMon(id)) {
            throw new IllegalArgumentException("Món đang có định lượng nguyên liệu. Hãy xóa định lượng trước hoặc đổi trạng thái thành Tạm hết.");
        }
        repository.delete(entity);
        repository.flush();
    }
}
