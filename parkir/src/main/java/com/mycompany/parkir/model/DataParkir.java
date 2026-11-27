package com.mycompany.parkir.model;

import java.time.LocalDateTime;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

// MODEL: satu baris pada tabel parkir
@Entity
@Table(name = "parkir")
public class DataParkir {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @Column(name = "plat_nomor")
    private String platNomor;

    @Column(name = "jenis")
    private String jenis;

    @Column(name = "jam_masuk")
    private LocalDateTime jamMasuk;

    @Column(name = "jam_keluar")
    private LocalDateTime jamKeluar;

    @Column(name = "total_bayar")
    private Integer totalBayar;

    public DataParkir() {
    }

    public Integer getId() {
        return id;
    }

    public String getPlatNomor() {
        return platNomor;
    }

    public void setPlatNomor(String platNomor) {
        this.platNomor = platNomor;
    }

    public String getJenis() {
        return jenis;
    }

    public void setJenis(String jenis) {
        this.jenis = jenis;
    }

    public LocalDateTime getJamMasuk() {
        return jamMasuk;
    }

    public void setJamMasuk(LocalDateTime jamMasuk) {
        this.jamMasuk = jamMasuk;
    }

    public LocalDateTime getJamKeluar() {
        return jamKeluar;
    }

    public void setJamKeluar(LocalDateTime jamKeluar) {
        this.jamKeluar = jamKeluar;
    }

    public Integer getTotalBayar() {
        return totalBayar;
    }

    public void setTotalBayar(Integer totalBayar) {
        this.totalBayar = totalBayar;
    }
}
