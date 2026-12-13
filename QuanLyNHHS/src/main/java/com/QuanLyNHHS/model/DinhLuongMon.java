package com.QuanLyNHHS.model;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "DINH_LUONG_MON")
public class DinhLuongMon {

    @EmbeddedId
    private DinhLuongMonId id = new DinhLuongMonId();

    @MapsId("maMon")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "MA_MON",
            nullable = false,
            foreignKey = @ForeignKey(name = "FK_DLM_MON_AN"))
    private MonAn monAn;

    @MapsId("maNl")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "MA_NL",
            nullable = false,
            foreignKey = @ForeignKey(name = "FK_DLM_NGUYEN_LIEU"))
    private NguyenLieu nguyenLieu;

    @Column(name = "DINH_MUC", nullable = false, precision = 10, scale = 4)
    private BigDecimal dinhMuc;

    public DinhLuongMon() {}

    public DinhLuongMon(MonAn monAn, NguyenLieu nguyenLieu, BigDecimal dinhMuc) {
        this.id = new DinhLuongMonId(monAn.getMaMon(), nguyenLieu.getMaNl());
        this.monAn = monAn;
        this.nguyenLieu = nguyenLieu;
        this.dinhMuc = dinhMuc;
    }

    public DinhLuongMonId getId() {
        return id;
    }

    public void setId(DinhLuongMonId id) {
        this.id = id;
    }

    public MonAn getMonAn() {
        return monAn;
    }

    public void setMonAn(MonAn monAn) {
        this.monAn = monAn;
    }

    public NguyenLieu getNguyenLieu() {
        return nguyenLieu;
    }

    public void setNguyenLieu(NguyenLieu nguyenLieu) {
        this.nguyenLieu = nguyenLieu;
    }

    public BigDecimal getDinhMuc() {
        return dinhMuc;
    }

    public void setDinhMuc(BigDecimal dinhMuc) {
        this.dinhMuc = dinhMuc;
    }
}
