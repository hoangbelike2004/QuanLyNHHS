package com.QuanLyNHHS.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class XuatKhoHoaDonId implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(name = "MA_HD")
    private Long maHd;

    @Column(name = "MA_NL")
    private Long maNl;

    public XuatKhoHoaDonId() {}

    public XuatKhoHoaDonId(Long maHd, Long maNl) {
        this.maHd = maHd;
        this.maNl = maNl;
    }

    public Long getMaHd() {
        return maHd;
    }

    public void setMaHd(Long maHd) {
        this.maHd = maHd;
    }

    public Long getMaNl() {
        return maNl;
    }

    public void setMaNl(Long maNl) {
        this.maNl = maNl;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof XuatKhoHoaDonId other)) return false;
        return Objects.equals(maHd, other.maHd) && Objects.equals(maNl, other.maNl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(maHd, maNl);
    }
}
