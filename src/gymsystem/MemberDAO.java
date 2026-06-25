package gymsystem;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    /**
     * Membuat format nomor member otomatis (Misal: GYM0001)
     */
    public String generateNoMember() throws SQLException {
        String sql = "INSERT INTO members (id_member, nama, total_bayar) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                int count = rs.getInt(1) + 1;
                return "GYM" + String.format("%04d", count);
            }
        }
        return "GYM0001";
    }

    /**
     * Menambahkan member baru ke database
     */
    public void addMember(Member m) throws SQLException {
        String sql = "INSERT INTO members (id_member, nama, no_telp, jenis_kelamin, paket, total_bayar, tgl_mulai, tgl_berakhir) VALUES (?,?,?,?,?,?,?,?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, m.getNoMember());
            ps.setString(2, m.getNama());
            ps.setString(3, m.getNoTelp()); 
            ps.setString(4, m.getJenisKelamin()); 
            ps.setString(5, m.getPaket());
            ps.setDouble(6, m.getHarga()); 
            ps.setDate(7, new java.sql.Date(m.getTglMulai().getTime()));
            ps.setDate(8, new java.sql.Date(m.getTglBerakhir().getTime()));
            ps.executeUpdate();
        }
    }

    /**
     * Menarik seluruh data member dari database
     */
    public List<Member> getAllMembers() throws SQLException {
        List<Member> list = new ArrayList<>();
        String sql = "SELECT * FROM members ORDER BY id_member DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Member m = new Member();
                m.setNoMember(rs.getString("id_member"));
                m.setNama(rs.getString("nama"));
                m.setNoTelp(rs.getString("no_telp")); 
                m.setJenisKelamin(rs.getString("jenis_kelamin")); 
                m.setPaket(rs.getString("paket"));
                m.setHarga(rs.getDouble("total_bayar"));
                m.setTglMulai(rs.getDate("tgl_mulai"));
                m.setTglBerakhir(rs.getDate("tgl_berakhir"));
                list.add(m);
            }
        }
        return list;
    }

    /**
     * Fungsi cari berdasarkan nama untuk filter data di JTable
     */
    public List<Member> searchMembersByName(String keyword) throws SQLException {
        List<Member> list = new ArrayList<>();
        String sql = "SELECT * FROM members WHERE nama LIKE ? ORDER BY id_member DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Member m = new Member();
                m.setNoMember(rs.getString("id_member"));
                m.setNama(rs.getString("nama"));
                m.setNoTelp(rs.getString("no_telp"));
                m.setJenisKelamin(rs.getString("jenis_kelamin"));
                m.setPaket(rs.getString("paket"));
                m.setHarga(rs.getDouble("total_bayar"));
                m.setTglMulai(rs.getDate("tgl_mulai"));
                m.setTglBerakhir(rs.getDate("tgl_berakhir"));
                list.add(m);
            }
        }
        return list;
    }

    /**
     * Menghapus member berdasarkan String ID Member
     */
    public void deleteMember(String idMember) throws SQLException {
        String sql = "DELETE FROM members WHERE id_member=?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, idMember);
            ps.executeUpdate();
        }
    }
}