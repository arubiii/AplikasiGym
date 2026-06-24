package gymsystem;

import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TransactionDAO {
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");

    public void addTransaction(Transaction t) throws SQLException {
        String sql = "INSERT INTO transactions (tipe, kategori, jumlah, tanggal, deskripsi) VALUES (?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, t.getTipe());
            ps.setString(2, t.getKategori());
            ps.setDouble(3, t.getJumlah());
            ps.setDate(4, new java.sql.Date(t.getTanggal().getTime()));
            ps.setString(5, t.getDeskripsi());
            ps.executeUpdate();
        }
    }

    public List<Transaction> getAllTransactions() throws SQLException {
        return getTransactionsByDate(null, null);
    }

    public List<Transaction> getTransactionsByDate(Date tanggalAwal, Date tanggalAkhir) throws SQLException {
        List<Transaction> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM transactions WHERE 1=1");
        if (tanggalAwal != null) {
            sql.append(" AND tanggal >= ?");
        }
        if (tanggalAkhir != null) {
            sql.append(" AND tanggal <= ?");
        }
        sql.append(" ORDER BY tanggal DESC");

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int index = 1;
            if (tanggalAwal != null) {
                ps.setDate(index++, new java.sql.Date(tanggalAwal.getTime()));
            }
            if (tanggalAkhir != null) {
                ps.setDate(index++, new java.sql.Date(tanggalAkhir.getTime()));
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Transaction t = new Transaction();
                t.setId(rs.getInt("id"));
                t.setTipe(rs.getString("tipe"));
                t.setKategori(rs.getString("kategori"));
                t.setJumlah(rs.getDouble("jumlah"));
                t.setTanggal(rs.getDate("tanggal"));
                t.setDeskripsi(rs.getString("deskripsi"));
                list.add(t);
            }
        }
        return list;
    }

    public double getTotalPemasukan() throws SQLException {
        return getTotalByTipe("Pemasukan");
    }

    public double getTotalPengeluaran() throws SQLException {
        return getTotalByTipe("Pengeluaran");
    }

    private double getTotalByTipe(String tipe) throws SQLException {
        String sql = "SELECT SUM(jumlah) FROM transactions WHERE tipe=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipe);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
            return 0;
        }
    }
}