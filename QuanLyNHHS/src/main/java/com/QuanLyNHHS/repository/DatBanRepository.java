package com.QuanLyNHHS.repository;

import com.QuanLyNHHS.model.DatBan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface DatBanRepository extends JpaRepository<DatBan, Long> {

    List<DatBan> findByKhachHang_MaKh(Long maKh);

    List<DatBan> findByBanAn_MaBan(Long maBan);

    List<DatBan> findByTrangThai(String trangThai);
}
