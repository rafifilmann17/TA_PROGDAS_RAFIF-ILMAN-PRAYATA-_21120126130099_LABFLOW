
package com.labflow.model;

import java.time.LocalDate;

public class Praktikum {

    private String namaPraktikum;
    private String mataKuliah;
    private LocalDate tanggal;
    private String status;

    public Praktikum(String namaPraktikum,
                     String mataKuliah,
                     LocalDate tanggal,
                     String status) {

        this.namaPraktikum = namaPraktikum;
        this.mataKuliah = mataKuliah;
        this.tanggal = tanggal;
        this.status = status;
    }

    public String getNamaPraktikum() {
        return namaPraktikum;
    }

    public String getMataKuliah() {
        return mataKuliah;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public String getStatus() {
        return status;
    }

    public void setNamaPraktikum(String namaPraktikum) {
        this.namaPraktikum = namaPraktikum;
    }

    public void setMataKuliah(String mataKuliah) {
        this.mataKuliah = mataKuliah;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
