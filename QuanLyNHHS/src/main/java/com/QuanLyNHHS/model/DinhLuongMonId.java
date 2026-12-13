package com.QuanLyNHHS.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class DinhLuongMonId implements Serializable {
    private static final long serialVersionUID = 1L;

    @Column(name = "MA_MON")
    private Long maMon;

    @Column(name = "MA_NL")
    private Long maNl;

    public DinhLuongMonId() {}

    public DinhLuongMonId(Long maMon, Long maNl) {
        this.maMon = maMon;
        this.maNl = maNl;
    }

    public Long getMaMon() {
        return maMon;
    }

    public void setMaMon(Long maMon) {
        this.maMon = maMon;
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
        if (!(o instanceof DinhLuongMonId other)) return false;
        return Objects.equals(maMon, other.maMon) && Objects.equals(maNl, other.maNl);
    }

    @Override
    public int hashCode() {
        return Objects.hash(maMon, maNl);
    }
}
