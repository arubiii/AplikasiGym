package gymsystem;

import java.util.Date;

public class Member {
    private int id;
    private String noMember;
    private String nama;
    private String noTelp;        // Ditambahkan
    private String jenisKelamin;  // Ditambahkan
    private String paket;
    private double harga;
    private Date tglMulai;
    private Date tglBerakhir;

    // Getter dan Setter ID
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    // Getter dan Setter No Member
    public String getNoMember() { return noMember; }
    public void setNoMember(String noMember) { this.noMember = noMember; }

    // Getter dan Setter Nama
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    // Getter dan Setter No Telp (BARU)
    public String getNoTelp() { return noTelp; }
    public void setNoTelp(String noTelp) { this.noTelp = noTelp; }

    // Getter dan Setter Jenis Kelamin (BARU)
    public String getJenisKelamin() { return jenisKelamin; }
    public void setJenisKelamin(String jenisKelamin) { this.jenisKelamin = jenisKelamin; }

    // Getter dan Setter Paket
    public String getPaket() { return paket; }
    public void setPaket(String paket) { this.paket = paket; }

    // Getter dan Setter Harga
    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }

    // Getter dan Setter Tanggal Mulai
    public Date getTglMulai() { return tglMulai; }
    public void setTglMulai(Date tglMulai) { this.tglMulai = tglMulai; }

    // Getter dan Setter Tanggal Berakhir
    public Date getTglBerakhir() { return tglBerakhir; }
    public void setTglBerakhir(Date tglBerakhir) { this.tglBerakhir = tglBerakhir; }
}