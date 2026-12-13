package com.QuanLyNHHS.repository;

import com.QuanLyNHHS.model.BanAn;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface BanAnRepository extends JpaRepository<BanAn, Long> {

    List<BanAn> findByTrangThai(String trangThai);

    List<BanAn> findByKhuVuc(String khuVuc);

    List<BanAn> findByTrangThaiIn(Collection<String> trangThais);

    Optional<BanAn> findFirstByTenBanIgnoreCaseAndKhuVucIgnoreCase(String tenBan, String khuVuc);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT b FROM BanAn b WHERE b.maBan = :id")
    Optional<BanAn> findForUpdate(@Param("id") Long id);
}
