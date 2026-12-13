package com.QuanLyNHHS.service;

import com.QuanLyNHHS.model.DinhLuongMon;
import com.QuanLyNHHS.model.MonAn;
import com.QuanLyNHHS.model.NguyenLieu;
import com.QuanLyNHHS.repository.DinhLuongMonRepository;
import com.QuanLyNHHS.repository.MonAnRepository;
import com.QuanLyNHHS.repository.NguyenLieuRepository;
import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class DinhLuongMonService {

    private static final BigDecimal MAX_DINH_MUC = new BigDecimal("999999.9999");

    private final DinhLuongMonRepository dinhLuongMonRepository;
    private final MonAnRepository monAnRepository;
    private final NguyenLieuRepository nguyenLieuRepository;

    public DinhLuongMonService(
            DinhLuongMonRepository dinhLuongMonRepository,
            MonAnRepository monAnRepository,
            NguyenLieuRepository nguyenLieuRepository) {
        this.dinhLuongMonRepository = dinhLuongMonRepository;
        this.monAnRepository = monAnRepository;
        this.nguyenLieuRepository = nguyenLieuRepository;
    }

    public List<DinhLuongMon> layTatCa() {
        return dinhLuongMonRepository.findAllByOrderById_MaMonAscId_MaNlAsc();
    }

    public List<DinhLuongMon> layTheoMon(Long maMon) {
        return dinhLuongMonRepository.findById_MaMonOrderById_MaNlAsc(maMon);
    }

    public Map<Long, List<DinhLuongMon>> nhomTheoMon() {
        return layTatCa().stream()
                .collect(Collectors.groupingBy(
                        d -> d.getId().getMaMon(),
                        LinkedHashMap::new,
                        Collectors.toList()));
    }

    public Map<Long, Long> demNguyenLieuTheoMon() {
        Map<Long, Long> ketQua = new LinkedHashMap<>();
        for (Object[] row : dinhLuongMonRepository.demNguyenLieuTheoMon()) {
            ketQua.put((Long) row[0], ((Number) row[1]).longValue());
        }
        return ketQua;
    }

    @Transactional
    public void luuDinhLuong(Long maMon, List<Long> maNlList, List<BigDecimal> dinhMucList) {
        MonAn monAn = monAnRepository.findById(maMon)
                .orElseThrow(() -> new EntityNotFoundException("Không tìm thấy món ăn."));

        Map<Long, BigDecimal> gop = new LinkedHashMap<>();
        if (maNlList != null && !maNlList.isEmpty()) {
            if (dinhMucList == null || maNlList.size() != dinhMucList.size()) {
                throw new IllegalArgumentException("Danh sách nguyên liệu và định mức không khớp.");
            }
            for (int i = 0; i < maNlList.size(); i++) {
                Long idNl = maNlList.get(i);
                BigDecimal muc = dinhMucList.get(i);
                if (idNl == null && muc == null) {
                    continue;
                }
                if (idNl == null) {
                    throw new IllegalArgumentException("Vui lòng chọn nguyên liệu cho từng dòng định lượng.");
                }
                if (muc == null || muc.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException("Định mức nguyên liệu phải lớn hơn 0.");
                }
                if (muc.stripTrailingZeros().scale() > 4) {
                    throw new IllegalArgumentException("Định mức chỉ được tối đa 4 chữ số thập phân.");
                }
                BigDecimal tongMuc = gop.merge(idNl, muc, BigDecimal::add);
                if (tongMuc.compareTo(MAX_DINH_MUC) > 0) {
                    throw new IllegalArgumentException("Định mức nguyên liệu vượt quá giới hạn cho phép.");
                }
            }
        }

        dinhLuongMonRepository.deleteById_MaMon(maMon);
        dinhLuongMonRepository.flush();

        for (Map.Entry<Long, BigDecimal> entry : gop.entrySet()) {
            NguyenLieu nl = nguyenLieuRepository.findById(entry.getKey())
                    .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy nguyên liệu: " + entry.getKey()));
            if (!"HOAT_DONG".equals(nl.getTrangThai())) {
                throw new IllegalArgumentException("Nguyên liệu '" + nl.getTenNl() + "' đang ngừng sử dụng.");
            }
            dinhLuongMonRepository.save(new DinhLuongMon(monAn, nl, entry.getValue()));
        }
        dinhLuongMonRepository.flush();
    }
}
