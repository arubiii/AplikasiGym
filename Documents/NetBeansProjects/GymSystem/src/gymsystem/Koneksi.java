/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package gymsystem;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
/**
 *
 * @author arubyy
 */
public class Koneksi {
    private static Connection mysqlkonek;
    
    public static Connection configDB() throws SQLException {
        try {
            // Registrasi driver JDBC MySQL
            Class.forName("com.mysql.cj.jdbc.Driver"); 
            
            // Link URL ke database MySQL Anda (gym_db)
            String url = "jdbc:mysql://localhost:3306/gym_db";
            String user = "root"; // sesuaikan user MySQL Anda jika bukan root
            String pass = "kocak1514";     // sesuaikan password MySQL Anda jika ada
            
            mysqlkonek = DriverManager.getConnection(url, user, pass);
        } catch (Exception e) {
            System.err.println("Koneksi Gagal: " + e.getMessage());
        }
        return mysqlkonek;
    }
}
