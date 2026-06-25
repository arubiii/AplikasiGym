package gymsystem;

import java.awt.*;
import javax.swing.*;

public class DashboardPanelOld extends JPanel {
    private MainFrame parent;
    private Color darkBg = new Color(20, 20, 25);

    public DashboardPanelOld(MainFrame parent) {
        this.parent = parent;
        setLayout(new GridBagLayout());
        setBackground(darkBg);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(20, 20, 20, 20);

        JLabel title = new JLabel("WELCOME TO GYM FITNESS CENTER");
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        title.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        add(title, gbc);

        JButton btnDaftar = createCard("DAFTAR MEMBER", "Daftarkan member baru", new Color(255, 70, 50));
        JButton btnData = createCard("DATA MEMBER", "Lihat semua member", new Color(41, 128, 185));
        JButton btnKeuangan = createCard("KEUANGAN", "Transaksi & laporan", new Color(46, 204, 113));

        btnDaftar.addActionListener(e -> parent.showPanel("DaftarMember"));
        btnData.addActionListener(e -> parent.showPanel("DataMember"));
        btnKeuangan.addActionListener(e -> parent.showPanel("Keuangan"));

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        add(btnDaftar, gbc);
        gbc.gridx = 1;
        add(btnData, gbc);
        gbc.gridx = 2;
        add(btnKeuangan, gbc);
    }

    private JButton createCard(String title, String desc, Color color) {
        JPanel panel = new JPanel(new GridLayout(2, 1));
        panel.setBackground(Color.BLACK); // Diubah ke Hitam Pekat
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 3),
            BorderFactory.createEmptyBorder(25, 30, 25, 30)
        ));
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        lblTitle.setForeground(Color.WHITE);
        
        JLabel lblDesc = new JLabel(desc);
        lblDesc.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblDesc.setHorizontalAlignment(SwingConstants.CENTER);
        lblDesc.setForeground(new Color(200, 200, 200));
        
        panel.add(lblTitle);
        panel.add(lblDesc);

        JButton btn = new JButton();
        btn.setLayout(new BorderLayout());
        btn.add(panel, BorderLayout.CENTER);
        btn.setPreferredSize(new Dimension(250, 140));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder());
        btn.setBackground(Color.BLACK); // Memastikan background luar tombol juga hitam
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}