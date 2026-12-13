package com.QuanLyNHHS.repository;

import com.QuanLyNHHS.model.BanAn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BanAnRepository extends JpaRepository<BanAn, Long> {

    List<BanAn> findByTrangThai(String trangThai);

    List<BanAn> findByKhuVuc(String khuVuc);
}
