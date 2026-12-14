package com.QuanLyNHHS.service;

import com.QuanLyNHHS.dto.LoaiMonForm;
import com.QuanLyNHHS.model.LoaiMon;
import com.QuanLyNHHS.repository.LoaiMonRepository;
import com.QuanLyNHHS.repository.MonAnRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

@Service
@Validated
@Transactional(readOnly = true)
public class LoaiMonService {
    private final LoaiMonRepository repository;
    private final MonAnRepository monAnRepository;

    public LoaiMonService(LoaiMonRepository repository, MonAnRepository monAnRepository) {
        this.repository = repository;
        this.monAnRepository = monAnRepository;
    }
    public List<LoaiMon> findAll() { return repository.findAll(); }
    public LoaiMon getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy loại món."));
    }
    public Map<Long, Long> demMonTheoLoai() {
        return monAnRepository.demMonTheoLoai().stream()
                .collect(Collectors.toMap(row -> (Long) row[0], row -> (Long) row[1]));
    }

    @Transactional
    public LoaiMon save(Long id, @NotNull @Valid LoaiMonForm form) {
        LoaiMon entity = id == null ? new LoaiMon() : getById(id);
        entity.setTenLoai(form.getTenLoai());
        entity.setMoTa(form.getMoTa());
        entity.setTrangThai(form.getTrangThai());
        return repository.saveAndFlush(entity);
    }
    @Transactional
    public void delete(Long id) {
        LoaiMon entity = getById(id);
        if (monAnRepository.existsByLoaiMon_MaLoai(id)) {
            throw new IllegalArgumentException("Loại món đang có món ăn. Hãy chuyển các món sang loại khác trước khi xóa.");
        }
        repository.delete(entity);
          repository.flush();
    }
}
