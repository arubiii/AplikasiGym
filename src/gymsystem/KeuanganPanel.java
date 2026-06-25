/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package gymsystem;

/**
 *
 * @author arubyy
 */
public class KeuanganPanel extends javax.swing.JPanel {

    /**
     * Creates new form KeuanganPanel
     */
private MainFrame mainFrame;
private TransactionDAO transactionDAO;
private java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("yyyy-MM-dd");
private java.text.NumberFormat nf = java.text.NumberFormat.getCurrencyInstance(new java.util.Locale("id", "ID"));
private javax.swing.table.DefaultTableModel tableModel;

public KeuanganPanel(MainFrame mainFrame) {
    this.mainFrame = mainFrame;
    this.transactionDAO = new TransactionDAO();

    initComponents(); // Method otomatis NetBeans, biarkan saja

    initCustomComponents(); // Ini fungsi tambahan yang akan kita buat setelah ini
}
private void initCustomComponents() {
    // 1. Mengonfigurasi model kolom tabel agar tidak bisa diedit langsung dengan mengetik
    String[] columns = {"ID", "Tipe", "Kategori", "Jumlah", "Tanggal", "Deskripsi"};
    tableModel = new javax.swing.table.DefaultTableModel(columns, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false; 
        }
    };
    table.setModel(tableModel);

    // 2. Mengisi pilihan Tanggal (1 - 31) menggunakan Array String
    String[] days = new String[31];
    for (int i = 0; i < 31; i++) {
        days[i] = String.valueOf(i + 1);
    }
    cbTgl.setModel(new javax.swing.DefaultComboBoxModel<>(days));
    cbTglF.setModel(new javax.swing.DefaultComboBoxModel<>(days));

    // 3. Mengisi pilihan Bulan (1 - 12) menggunakan Array String
    String[] months = new String[12];
    for (int i = 0; i < 12; i++) {
        months[i] = String.valueOf(i + 1);
    }
    cbBln.setModel(new javax.swing.DefaultComboBoxModel<>(months));
    cbBlnF.setModel(new javax.swing.DefaultComboBoxModel<>(months));

    // 4. Mengisi pilihan Tahun menggunakan Array String
    String[] years = new String[11];
    int currentYear = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR);
    for (int i = 0; i < 11; i++) {
        years[i] = String.valueOf((currentYear - 5) + i);
    }
    cbThn.setModel(new javax.swing.DefaultComboBoxModel<>(years));
    cbThnF.setModel(new javax.swing.DefaultComboBoxModel<>(years));

    // 5. Mengatur combo box ke tanggal hari ini secara otomatis (di-convert ke String)
    java.util.Calendar cal = java.util.Calendar.getInstance();
    cbTgl.setSelectedItem(String.valueOf(cal.get(java.util.Calendar.DAY_OF_MONTH)));
    cbBln.setSelectedItem(String.valueOf(cal.get(java.util.Calendar.MONTH) + 1));
    cbThn.setSelectedItem(String.valueOf(cal.get(java.util.Calendar.YEAR)));
    
    cbTglF.setSelectedItem(String.valueOf(cal.get(java.util.Calendar.DAY_OF_MONTH)));
    cbBlnF.setSelectedItem(String.valueOf(cal.get(java.util.Calendar.MONTH) + 1));
    cbThnF.setSelectedItem(String.valueOf(cal.get(java.util.Calendar.YEAR)));
    
    // Mengatur pilihan tipe transaksi
    cbTipe.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Pemasukan", "Pengeluaran" }));

    // 6. Memanggil fungsi untuk menarik data awal dari SQL database
    loadDataAndSummary();
}

public void loadDataAndSummary() {
    try {
        // Mengambil semua list transaksi dari database
        java.util.List<Transaction> list = transactionDAO.getAllTransactions();
        populateTable(list);
        
        // Mengambil total nilai uang dan menghitung saldo akhir
        double totalPemasukan = transactionDAO.getTotalPemasukan();
        double totalPengeluaran = transactionDAO.getTotalPengeluaran();
        double saldoAkhir = totalPemasukan - totalPengeluaran;

        // Memasukkan teks nominal uang yang sudah diformat Rupiah ke Label GUI
        lblTotalPemasukan.setText(nf.format(totalPemasukan));
        lblTotalPengeluaran.setText(nf.format(totalPengeluaran));
        lblSaldoAkhir.setText(nf.format(saldoAkhir));
    } catch (java.sql.SQLException ex) {
        javax.swing.JOptionPane.showMessageDialog(this, "Gagal memuat data keuangan: " + ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
    }
}

private void populateTable(java.util.List<Transaction> list) {
    // Mengosongkan baris tabel lama sebelum diisi data baru
    tableModel.setRowCount(0);
    
    // Looping untuk memasukkan data transaksi ke baris tabel
    for (Transaction t : list) {
        Object[] row = {
            t.getId(),
            t.getTipe(),
            t.getKategori(),
            nf.format(t.getJumlah()),
            sdf.format(t.getTanggal()),
            t.getDeskripsi()
        };
        tableModel.addRow(row);
    }
}
// 1. Fungsi pembantu untuk mengambil tanggal dari ComboBox String
    private java.util.Date getSelectedDate(javax.swing.JComboBox<String> cbD, javax.swing.JComboBox<String> cbM, javax.swing.JComboBox<String> cbY) {
        int day = Integer.parseInt((String) cbD.getSelectedItem());
        int month = Integer.parseInt((String) cbM.getSelectedItem()) - 1; // Bulan di Java dimulai dari 0
        int year = Integer.parseInt((String) cbY.getSelectedItem());
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(year, month, day, 0, 0, 0);
        return cal.getTime();
    }

    // 2. Fungsi Eksekusi Tambah Transaksi
    private void prosesTambahTransaksi() {
        String tipe = (String) cbTipe.getSelectedItem();
        String jmlStr = txtJumlah.getText().trim();
        String deskripsi = txtDeskripsi.getText().trim();
        java.util.Date tanggal = getSelectedDate(cbTgl, cbBln, cbThn);

        if (jmlStr.isEmpty() || deskripsi.isEmpty()) {
            javax.swing.JOptionPane.showMessageDialog(this, "Semua input harus diisi!", "Peringatan", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double jumlah = Double.parseDouble(jmlStr);
            Transaction t = new Transaction(0, tipe, "Umum", jumlah, tanggal, deskripsi);
            transactionDAO.addTransaction(t);
            
            javax.swing.JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan!", "Sukses", javax.swing.JOptionPane.INFORMATION_MESSAGE);
            txtJumlah.setText("");
            txtDeskripsi.setText("");
            loadDataAndSummary(); // Refresh tabel setelah nambah data
        } catch (NumberFormatException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Format jumlah uang harus berupa angka!", "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        } catch (java.sql.SQLException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    // 3. Fungsi Eksekusi Filter
    private void prosesFilterTransaksi() {
        java.util.Date targetDate = getSelectedDate(cbTglF, cbBlnF, cbThnF);
        java.util.Calendar calStart = java.util.Calendar.getInstance();
        java.util.Calendar calEnd = java.util.Calendar.getInstance();
        calStart.setTime(targetDate);
        calEnd.setTime(targetDate);

        if (rbHarian.isSelected()) {
            calStart.set(java.util.Calendar.HOUR_OF_DAY, 0);
            calStart.set(java.util.Calendar.MINUTE, 0);
            calStart.set(java.util.Calendar.SECOND, 0);
            calEnd.set(java.util.Calendar.HOUR_OF_DAY, 23);
            calEnd.set(java.util.Calendar.MINUTE, 59);
            calEnd.set(java.util.Calendar.SECOND, 59);
        } else if (rbBulanan.isSelected()) {
            calStart.set(java.util.Calendar.DAY_OF_MONTH, 1);
            calEnd.set(java.util.Calendar.DAY_OF_MONTH, calEnd.getActualMaximum(java.util.Calendar.DAY_OF_MONTH));
        } else if (rbTahunan.isSelected()) {
            calStart.set(java.util.Calendar.DAY_OF_YEAR, 1);
            calEnd.set(java.util.Calendar.DAY_OF_YEAR, calEnd.getActualMaximum(java.util.Calendar.DAY_OF_YEAR));
        } else {
            javax.swing.JOptionPane.showMessageDialog(this, "Pilih opsi filter (Harian/Bulanan/Tahunan) dahulu!", "Peringatan", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            java.util.List<Transaction> filteredList = transactionDAO.getTransactionsByDate(calStart.getTime(), calEnd.getTime());
            populateTable(filteredList);
        } catch (java.sql.SQLException ex) {
            javax.swing.JOptionPane.showMessageDialog(this, "Gagal memfilter: " + ex.getMessage(), "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }


    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        buttonGroup1 = new javax.swing.ButtonGroup();
        btnBack = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        cbTipe = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        txtJumlah = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtDeskripsi = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        cbTgl = new javax.swing.JComboBox<>();
        cbBln = new javax.swing.JComboBox<>();
        cbThn = new javax.swing.JComboBox<>();
        btnTambah = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        rbHarian = new javax.swing.JRadioButton();
        rbBulanan = new javax.swing.JRadioButton();
        rbTahunan = new javax.swing.JRadioButton();
        cbTglF = new javax.swing.JComboBox<>();
        cbBlnF = new javax.swing.JComboBox<>();
        cbThnF = new javax.swing.JComboBox<>();
        btnTampilkan = new javax.swing.JButton();
        btnRefresh = new javax.swing.JButton();
        lblTotalPemasukan = new javax.swing.JLabel();
        lblTotalPengeluaran = new javax.swing.JLabel();
        lblSaldoAkhir = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        table = new javax.swing.JTable();

        setBackground(new java.awt.Color(20, 20, 25));

        btnBack.setText("← BACK");
        btnBack.addActionListener(this::btnBackActionPerformed);

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("KEUANGAN");

        jPanel1.setBackground(new java.awt.Color(30, 30, 40));
        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Input Transaksi Baru", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 12), new java.awt.Color(255, 255, 255))); // NOI18N

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("Tipe");

        cbTipe.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setForeground(new java.awt.Color(255, 255, 255));
        jLabel3.setText("Jumlah");

        txtJumlah.addActionListener(this::txtJumlahActionPerformed);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("Deskripsi");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(255, 255, 255));
        jLabel5.setText("Tanggal");

        cbTgl.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cbBln.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cbThn.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnTambah.setBackground(new java.awt.Color(51, 255, 51));
        btnTambah.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnTambah.setForeground(new java.awt.Color(255, 255, 255));
        btnTambah.setText("Tambah");
        btnTambah.addActionListener(this::btnTambahActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                        .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                            .addComponent(jLabel4)
                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                            .addComponent(txtDeskripsi))
                        .addGroup(jPanel1Layout.createSequentialGroup()
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addComponent(jLabel3)
                                .addComponent(jLabel2))
                            .addGap(22, 22, 22)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(cbTipe, 0, 148, Short.MAX_VALUE)
                                .addComponent(txtJumlah))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addGap(18, 18, 18)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btnTambah)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(cbTgl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cbBln, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(cbThn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cbTipe, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtJumlah, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtDeskripsi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cbTgl, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbBln, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbThn, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(27, 27, 27)
                .addComponent(btnTambah)
                .addContainerGap(32, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(30, 30, 40));
        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "Filter & Ringkasan Transaksi", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 12), new java.awt.Color(255, 255, 255))); // NOI18N

        buttonGroup1.add(rbHarian);
        rbHarian.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        rbHarian.setForeground(new java.awt.Color(255, 255, 255));
        rbHarian.setText("Harian");
        rbHarian.addActionListener(this::rbHarianActionPerformed);

        buttonGroup1.add(rbBulanan);
        rbBulanan.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        rbBulanan.setForeground(new java.awt.Color(255, 255, 255));
        rbBulanan.setText("Bulanan");
        rbBulanan.addActionListener(this::rbBulananActionPerformed);

        buttonGroup1.add(rbTahunan);
        rbTahunan.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        rbTahunan.setForeground(new java.awt.Color(255, 255, 255));
        rbTahunan.setText("Tahunan");
        rbTahunan.addActionListener(this::rbTahunanActionPerformed);

        cbTglF.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cbBlnF.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        cbThnF.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        btnTampilkan.setText("Tampilkan");
        btnTampilkan.addActionListener(this::btnTampilkanActionPerformed);

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);

        lblTotalPemasukan.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTotalPemasukan.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalPemasukan.setText("Total Pemasukan : RP 0 ");

        lblTotalPengeluaran.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblTotalPengeluaran.setForeground(new java.awt.Color(255, 255, 255));
        lblTotalPengeluaran.setText("Total Pengeluaran : RP 0");

        lblSaldoAkhir.setFont(lblSaldoAkhir.getFont().deriveFont(lblSaldoAkhir.getFont().getStyle() | java.awt.Font.BOLD));
        lblSaldoAkhir.setForeground(new java.awt.Color(255, 255, 255));
        lblSaldoAkhir.setText("Saldo Akhir : RP 0");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(rbHarian)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(rbBulanan)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(rbTahunan))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(cbTglF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cbBlnF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cbThnF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addComponent(btnTampilkan)
                        .addGap(18, 18, 18)
                        .addComponent(btnRefresh))
                    .addComponent(lblTotalPemasukan)
                    .addComponent(lblTotalPengeluaran)
                    .addComponent(lblSaldoAkhir))
                .addContainerGap(13, Short.MAX_VALUE))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(rbHarian)
                    .addComponent(rbBulanan)
                    .addComponent(rbTahunan))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cbTglF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbBlnF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cbThnF, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnTampilkan)
                    .addComponent(btnRefresh))
                .addGap(18, 18, 18)
                .addComponent(lblTotalPemasukan)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblTotalPengeluaran)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblSaldoAkhir)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        table.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Tipe", "Kategori", "Jumlah", "Tanggal", "Deskripsi"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(table);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(16, 16, 16)
                        .addComponent(btnBack)
                        .addGap(125, 125, 125)
                        .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 112, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnBack))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 351, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(36, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        // TODO add your handling code here:
        mainFrame.showPanel("Dashboard");
    }//GEN-LAST:event_btnBackActionPerformed

    private void txtJumlahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtJumlahActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtJumlahActionPerformed

    private void btnTambahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTambahActionPerformed
        // TODO add your handling code here:
        prosesTambahTransaksi();
        
    }//GEN-LAST:event_btnTambahActionPerformed

    private void rbHarianActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbHarianActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbHarianActionPerformed

    private void rbBulananActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbBulananActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbBulananActionPerformed

    private void rbTahunanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_rbTahunanActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_rbTahunanActionPerformed

    private void btnTampilkanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTampilkanActionPerformed
        // TODO add your handling code here:
        prosesFilterTransaksi();
    }//GEN-LAST:event_btnTampilkanActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        // TODO add your handling code here:
        loadDataAndSummary();
    }//GEN-LAST:event_btnRefreshActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JButton btnTambah;
    private javax.swing.JButton btnTampilkan;
    private javax.swing.ButtonGroup buttonGroup1;
    private javax.swing.JComboBox<String> cbBln;
    private javax.swing.JComboBox<String> cbBlnF;
    private javax.swing.JComboBox<String> cbTgl;
    private javax.swing.JComboBox<String> cbTglF;
    private javax.swing.JComboBox<String> cbThn;
    private javax.swing.JComboBox<String> cbThnF;
    private javax.swing.JComboBox<String> cbTipe;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblSaldoAkhir;
    private javax.swing.JLabel lblTotalPemasukan;
    private javax.swing.JLabel lblTotalPengeluaran;
    private javax.swing.JRadioButton rbBulanan;
    private javax.swing.JRadioButton rbHarian;
    private javax.swing.JRadioButton rbTahunan;
    private javax.swing.JTable table;
    private javax.swing.JTextField txtDeskripsi;
    private javax.swing.JTextField txtJumlah;
    // End of variables declaration//GEN-END:variables
}
