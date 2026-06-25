package gymsystem;

import java.util.Date;

public class Transaction {
    private int id;
    private String tipe;
    private String kategori;
    private double jumlah;
    private Date tanggal;
    private String deskripsi;

    public Transaction() {}

    public Transaction(int id, String tipe, String kategori, double jumlah, Date tanggal, String deskripsi) {
        this.id = id;
        this.tipe = tipe;
        this.kategori = kategori;
        this.jumlah = jumlah;
        this.tanggal = tanggal;
        this.deskripsi = deskripsi;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTipe() { return tipe; }
    public void setTipe(String tipe) { this.tipe = tipe; }
    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }
    public double getJumlah() { return jumlah; }
    public void setJumlah(double jumlah) { this.jumlah = jumlah; }
    public Date getTanggal() { return tanggal; }
    public void setTanggal(Date tanggal) { this.tanggal = tanggal; }
    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }
}