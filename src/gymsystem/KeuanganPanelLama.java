/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */


/**
 *
 * @author arubyy
 */
package gymsystem;

import java.awt.*;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

public class KeuanganPanelLama extends JPanel {
    private MainFrame mainFrame;
    private SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    private NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    // 1. Komponen Form Input Transaksi
    private JComboBox<String> cbTipe, cbKategori;
    private JTextField txtJumlah, txtDeskripsi;
    private JComboBox<Integer> cbTgl, cbBln, cbThn;
    private JButton btnTambah;
    
    // 2. Komponen Filter Data
    private JRadioButton rbHarian, rbBulanan, rbTahunan;
    private JComboBox<Integer> cbTglF, cbBlnF, cbThnF;
    private JButton btnTampilkan, btnRefresh;

    // 3. Komponen Ringkasan Kas (Card Label)
    private JLabel lblTotalPemasukan, lblTotalPengeluaran, lblSaldoAkhir;
    
    // 4. Komponen Tabel Histori
    private JTable table;
    private DefaultTableModel tableModel;
    
    // 5. Pengaturan Tema Warna Gelap (Dark Mode Gym)
    private Color darkBg = new Color(20, 20, 25);
    private Color darkPanel = new Color(30, 30, 40);
    private Color boxBg = new Color(45, 45, 55);

    public KeuanganPanelLama(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        
        setLayout(new BorderLayout(15, 15));
        setBackground(darkBg);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        initDesainKu(); 
    }

    private void initDesainKu() {
        // ===== PANEL ATAS: HEADER & TOMBOL BACK =====
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(darkBg);

        JButton btnBack = new JButton("← BACK");
        btnBack.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btnBack.setOpaque(false);
        btnBack.setContentAreaFilled(false);
        btnBack.setBorderPainted(false);
        btnBack.setForeground(Color.LIGHT_GRAY);
        btnBack.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnBack.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBack.setFocusPainted(false);

        btnBack.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) { btnBack.setForeground(Color.WHITE); }
            @Override
            public void mouseExited(java.awt.event.MouseEvent e) { btnBack.setForeground(Color.LIGHT_GRAY); }
        });
        btnBack.addActionListener(e -> mainFrame.showPanel("Dashboard"));

        JLabel lblTitle = new JLabel("MANAJEMEN KEUANGAN GYM", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);

        topPanel.add(btnBack, BorderLayout.WEST);
        topPanel.add(lblTitle, BorderLayout.CENTER);

        JPanel spacer = new JPanel();
        spacer.setBackground(darkBg);
        spacer.setPreferredSize(new Dimension(100, 10));
        topPanel.add(spacer, BorderLayout.EAST);

        // ===== PANEL TENGAH: FORM INPUT & SUMMARY CARD =====
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(darkBg);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.BOTH;

        // A. Form Input Transaksi Baru
        JPanel inputPanel = new JPanel(new GridBagLayout());
        inputPanel.setBackground(darkPanel);
        inputPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 100)), "INPUT TRANSAKSI",
            TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 12), Color.WHITE
        ));

        GridBagConstraints gbcIn = new GridBagConstraints();
        gbcIn.insets = new Insets(6, 10, 6, 10);
        gbcIn.fill = GridBagConstraints.HORIZONTAL;

        gbcIn.gridx = 0; gbcIn.gridy = 0;
        inputPanel.add(createLabel("Tipe Transaksi :"), gbcIn);
        gbcIn.gridx = 1;
        cbTipe = new JComboBox<>(new String[]{"Pemasukan", "Pengeluaran"});
        cbTipe.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inputPanel.add(cbTipe, gbcIn);

        gbcIn.gridx = 0; gbcIn.gridy = 1;
        inputPanel.add(createLabel("Kategori :"), gbcIn);
        gbcIn.gridx = 1;
        cbKategori = new JComboBox<>(new String[]{"Pendaftaran Member", "Iuran Bulanan", "Gaji Karyawan", "Alat & Operasional", "Lain-lain"});
        cbKategori.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        inputPanel.add(cbKategori, gbcIn);

        gbcIn.gridx = 0; gbcIn.gridy = 2;
        inputPanel.add(createLabel("Jumlah Uang (Rp) :"), gbcIn);
        gbcIn.gridx = 1;
        txtJumlah = new JTextField(15);
        adjustInputStyle(txtJumlah);
        inputPanel.add(txtJumlah, gbcIn);

        gbcIn.gridx = 0; gbcIn.gridy = 3;
        inputPanel.add(createLabel("Deskripsi / Ket :"), gbcIn);
        gbcIn.gridx = 1;
        txtDeskripsi = new JTextField(15);
        adjustInputStyle(txtDeskripsi);
        inputPanel.add(txtDeskripsi, gbcIn);

        gbcIn.gridx = 0; gbcIn.gridy = 4;
        inputPanel.add(createLabel("Tanggal :"), gbcIn);
        gbcIn.gridx = 1;
        JPanel tglPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        tglPanel.setBackground(darkPanel);
        cbTgl = new JComboBox<>(); cbBln = new JComboBox<>(); cbThn = new JComboBox<>();
        initDropdownTanggal(cbTgl, cbBln, cbThn);
        tglPanel.add(cbTgl); tglPanel.add(cbBln); tglPanel.add(cbThn);
        inputPanel.add(tglPanel, gbcIn);

        gbcIn.gridx = 0; gbcIn.gridy = 5; gbcIn.gridwidth = 2;
        btnTambah = new JButton("SIMPAN TRANSAKSI");
        adjustButtonStyle(btnTambah, new Color(46, 204, 113));
        inputPanel.add(btnTambah, gbcIn);

        // B. Ringkasan Kas (Card Info Saldo)
        JPanel summaryPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        summaryPanel.setBackground(darkBg);

        lblTotalPemasukan = createCardLabel("Total Pemasukan: Rp 0", new Color(46, 204, 113));
        lblTotalPengeluaran = createCardLabel("Total Pengeluaran: Rp 0", new Color(231, 76, 60));
        lblSaldoAkhir = createCardLabel("Saldo Kas Akhir: Rp 0", new Color(241, 196, 15));

        summaryPanel.add(lblTotalPemasukan);
        summaryPanel.add(lblTotalPengeluaran);
        summaryPanel.add(lblSaldoAkhir);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.5; gbc.weighty = 1.0;
        centerPanel.add(inputPanel, gbc);
        gbc.gridx = 1; gbc.weightx = 0.5;
        centerPanel.add(summaryPanel, gbc);

        // ===== PANEL BAWAH: FILTER & TABEL HISTORI =====
        JPanel bottomPanel = new JPanel(new BorderLayout(10, 10));
        bottomPanel.setBackground(darkBg);

        // Bagian Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 5));
        filterPanel.setBackground(darkPanel);
        filterPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 100)), "FILTER HISTORI",
            TitledBorder.LEFT, TitledBorder.TOP, new Font("Segoe UI", Font.BOLD, 12), Color.WHITE
        ));

        rbHarian = new JRadioButton("Harian", true);
        rbBulanan = new JRadioButton("Bulanan");
        rbTahunan = new JRadioButton("Tahunan");
        ButtonGroup bgFilter = new ButtonGroup();
        bgFilter.add(rbHarian); bgFilter.add(rbBulanan); bgFilter.add(rbTahunan);
        
        rbHarian.setBackground(darkPanel); rbHarian.setForeground(Color.WHITE);
        rbBulanan.setBackground(darkPanel); rbBulanan.setForeground(Color.WHITE);
        rbTahunan.setBackground(darkPanel); rbTahunan.setForeground(Color.WHITE);

        cbTglF = new JComboBox<>(); cbBlnF = new JComboBox<>(); cbThnF = new JComboBox<>();
        initDropdownTanggal(cbTglF, cbBlnF, cbThnF);

        btnTampilkan = new JButton("Filter");
        adjustActionButtons(btnTampilkan, new Color(52, 152, 219));

        btnRefresh = new JButton("Reset");
        adjustActionButtons(btnRefresh, new Color(149, 165, 166));

        filterPanel.add(rbHarian); filterPanel.add(rbBulanan); filterPanel.add(rbTahunan);
        filterPanel.add(cbTglF); filterPanel.add(cbBlnF); filterPanel.add(cbThnF);
        filterPanel.add(btnTampilkan); filterPanel.add(btnRefresh);

        // Bagian Desain JTable
        String[] columns = {"ID", "Tanggal", "Tipe", "Kategori", "Jumlah Uang", "Deskripsi"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setBackground(darkPanel);
        table.setForeground(Color.WHITE);
        table.setGridColor(new Color(60, 60, 75));
        table.setRowHeight(25);

        JTableHeader header = table.getTableHeader();
        header.setBackground(Color.WHITE);
        header.setForeground(Color.BLACK);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(new Dimension(900, 230));
        scrollPane.getViewport().setBackground(darkPanel);

        bottomPanel.add(filterPanel, BorderLayout.NORTH);
        bottomPanel.add(scrollPane, BorderLayout.CENTER);

        // Satukan Semua Sub-Panel ke Layar Utama KeuanganPanelLama
        add(topPanel, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.BOLD, 13));
        l.setForeground(Color.WHITE);
        return l;
    }

    private JLabel createCardLabel(String text, Color borderColor) {
        JLabel l = new JLabel(text, JLabel.CENTER);
        l.setFont(new Font("Segoe UI", Font.BOLD, 15));
        l.setForeground(Color.WHITE);
        l.setBackground(darkPanel);
        l.setOpaque(true);
        l.setBorder(BorderFactory.createLineBorder(borderColor, 2));
        return l;
    }

    private void adjustInputStyle(JTextField txt) {
        txt.setBackground(boxBg);
        txt.setForeground(Color.WHITE);
        txt.setCaretColor(Color.WHITE);
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txt.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(80, 80, 100), 1),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
    }

    private void adjustButtonStyle(JButton btn, Color bg) {
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
    }

    private void adjustActionButtons(JButton btn, Color bg) {
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        btn.setPreferredSize(new Dimension(80, 26));
    }

    private void initDropdownTanggal(JComboBox<Integer> d, JComboBox<Integer> m, JComboBox<Integer> y) {
        d.removeAllItems(); m.removeAllItems(); y.removeAllItems();
        for (int i = 1; i <= 31; i++) d.addItem(i);
        for (int i = 1; i <= 12; i++) m.addItem(i);
        int thnCurrent = Calendar.getInstance().get(Calendar.YEAR);
        for (int i = thnCurrent - 2; i <= thnCurrent + 2; i++) y.addItem(i);

        Calendar c = Calendar.getInstance();
        d.setSelectedItem(c.get(Calendar.DATE));
        m.setSelectedItem(c.get(Calendar.MONTH) + 1);
        y.setSelectedItem(c.get(Calendar.YEAR));
    }
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 300, Short.MAX_VALUE)
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    // End of variables declaration//GEN-END:variables
}
