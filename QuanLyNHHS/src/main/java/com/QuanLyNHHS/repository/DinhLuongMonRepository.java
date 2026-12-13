package com.QuanLyNHHS.repository;

import com.QuanLyNHHS.model.DinhLuongMon;
import com.QuanLyNHHS.model.DinhLuongMonId;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DinhLuongMonRepository extends JpaRepository<DinhLuongMon, DinhLuongMonId> {

    @EntityGraph(attributePaths = {"monAn", "nguyenLieu"})
    List<DinhLuongMon> findById_MaMonOrderById_MaNlAsc(Long maMon);

    @EntityGraph(attributePaths = {"monAn", "nguyenLieu"})
    List<DinhLuongMon> findById_MaMonIn(Collection<Long> maMons);

    @EntityGraph(attributePaths = {"monAn", "nguyenLieu"})
    List<DinhLuongMon> findAllByOrderById_MaMonAscId_MaNlAsc();

    boolean existsById_MaMon(Long maMon);

    boolean existsById_MaNl(Long maNl);

    void deleteById_MaMon(Long maMon);

    @Query("SELECT d.id.maMon, COUNT(d) FROM DinhLuongMon d GROUP BY d.id.maMon")
    List<Object[]> demNguyenLieuTheoMon();
}
