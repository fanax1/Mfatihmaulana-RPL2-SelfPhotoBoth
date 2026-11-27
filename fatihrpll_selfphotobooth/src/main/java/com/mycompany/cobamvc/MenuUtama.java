package com.mycompany.cobamvc;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Timestamp;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.swing.JRViewer;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.jdbc.Work;

public class MenuUtama extends JFrame {

    // Komponen Data Template
    private final JTextField txtKodeTpl = new JTextField();
    private final JTextField txtNamaTpl = new JTextField();
    private final JTextField txtHargaTpl = new JTextField();
    private final JTextField txtStokKertas = new JTextField();
    private final DefaultTableModel modelTemplate;
    private final JTable tableTemplate;
    private int selectedTemplateId = -1;

    // Komponen Transaksi Sesi
    private final JTextField txtKodeSesi = new JTextField();
    private final JTextField txtEmail = new JTextField();
    private final JComboBox<String> cmbTemplate = new JComboBox<>();
    private final JTextField txtJumlahCetak = new JTextField("1");
    private final JComboBox<String> cmbStatusBayar = new JComboBox<>(new String[]{"Sudah Dibayar", "Belum Dibayar"});
    private final DefaultTableModel modelTransaksi;
    private final JTable tableTransaksi;
    private int selectedTransaksiId = -1;

    // Komponen Laporan (Model Terpisah 6 Kolom)
    private final DefaultTableModel modelLaporan;
    private final JTable tableLaporan;

    // Label Angka Statistik Dashboard Modern
    private final JLabel lblAngkaSesi = new JLabel("0 Sesi");
    private final JLabel lblAngkaPendapatan = new JLabel("Rp 0");
    private final JLabel lblAngkaTemplate = new JLabel("0 Template");

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    public MenuUtama() {
        setTitle("Admin Self-Service Photobooth");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // ================= SIDEBAR KIRI =================
        JPanel sidebar = new JPanel();
        sidebar.setBackground(new Color(24, 28, 36));
        sidebar.setPreferredSize(new Dimension(220, 600));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(28, 16, 25, 16));

        JLabel lblBrand = new JLabel("PHOTOBOOTH ADMIN");
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblBrand.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubBrand = new JLabel("Management Studio");
        lblSubBrand.setForeground(new Color(148, 163, 184));
        lblSubBrand.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblSubBrand.setAlignmentX(Component.CENTER_ALIGNMENT);

        sidebar.add(lblBrand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        sidebar.add(lblSubBrand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 30)));

        JButton btnDashboard = createSidebarButton("Dashboard");
        JButton btnTemplate = createSidebarButton("Data Template");
        JButton btnTransaksi = createSidebarButton("Transaksi");
        JButton btnLaporan = createSidebarButton("Laporan");
        JButton btnLogout = createSidebarButton("Logout");
        btnLogout.setBackground(new Color(185, 28, 28));
        btnLogout.setForeground(Color.WHITE);

        sidebar.add(btnDashboard);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));
        sidebar.add(btnTemplate);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));
        sidebar.add(btnTransaksi);
        sidebar.add(Box.createRigidArea(new Dimension(0, 12)));
        sidebar.add(btnLaporan);
        sidebar.add(Box.createVerticalGlue());
        sidebar.add(btnLogout);

        add(sidebar, BorderLayout.WEST);

        // ================= 1. PANEL DATA TEMPLATE =================
        JPanel panelTemplate = new JPanel(new BorderLayout(10, 15));
        panelTemplate.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelTemplate.setBackground(new Color(244, 246, 249));

        JPanel topTpl = new JPanel(new BorderLayout(10, 10));
        topTpl.setOpaque(false);

        JPanel gridTpl = new JPanel(new GridLayout(2, 4, 12, 4));
        gridTpl.setOpaque(false);
        gridTpl.add(new JLabel("Kode Template"));
        gridTpl.add(new JLabel("Nama Template Bingkai"));
        gridTpl.add(new JLabel("Harga / Cetak (Rp)"));
        gridTpl.add(new JLabel("Stok Kertas"));
        gridTpl.add(txtKodeTpl);
        gridTpl.add(txtNamaTpl);
        gridTpl.add(txtHargaTpl);
        gridTpl.add(txtStokKertas);

        JPanel btnRowTpl = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnRowTpl.setOpaque(false);
        JButton btnTambahTpl = new JButton("Tambah");
        JButton btnUbahTpl = new JButton("Ubah");
        JButton btnHapusTpl = new JButton("Hapus");
        JButton btnBersihTpl = new JButton("Bersihkan");
        btnRowTpl.add(btnTambahTpl);
        btnRowTpl.add(btnUbahTpl);
        btnRowTpl.add(btnHapusTpl);
        btnRowTpl.add(btnBersihTpl);

        topTpl.add(gridTpl, BorderLayout.NORTH);
        topTpl.add(btnRowTpl, BorderLayout.CENTER);
        panelTemplate.add(topTpl, BorderLayout.NORTH);

        String[] colTpl = {"ID", "Kode", "Nama Template", "Harga", "Stok"};
        modelTemplate = new DefaultTableModel(colTpl, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableTemplate = new JTable(modelTemplate);
        tableTemplate.setRowHeight(24);
        panelTemplate.add(new JScrollPane(tableTemplate), BorderLayout.CENTER);

        // ================= 2. PANEL TRANSAKSI SESI =================
        JPanel panelTransaksi = new JPanel(new BorderLayout(10, 15));
        panelTransaksi.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelTransaksi.setBackground(new Color(244, 246, 249));

        JPanel topTrx = new JPanel(new BorderLayout(10, 10));
        topTrx.setOpaque(false);

        JPanel gridTrx = new JPanel(new GridLayout(2, 5, 10, 4));
        gridTrx.setOpaque(false);
        gridTrx.add(new JLabel("Kode Sesi"));
        gridTrx.add(new JLabel("Email Pelanggan"));
        gridTrx.add(new JLabel("Pilih Template"));
        gridTrx.add(new JLabel("Jml Cetakan (1-10)"));
        gridTrx.add(new JLabel("Status Pembayaran"));
        gridTrx.add(txtKodeSesi);
        gridTrx.add(txtEmail);
        gridTrx.add(cmbTemplate);
        gridTrx.add(txtJumlahCetak);
        gridTrx.add(cmbStatusBayar);

        JPanel btnRowTrx = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 5));
        btnRowTrx.setOpaque(false);
        JButton btnSimpanTrx = new JButton("Catat Transaksi");
        JButton btnUpdateStatus = new JButton("Ubah Status Bayar");
        JButton btnHapusTrx = new JButton("Hapus");
        JButton btnResetTrx = new JButton("Sesi Baru");
        btnRowTrx.add(btnSimpanTrx);
        btnRowTrx.add(btnUpdateStatus);
        btnRowTrx.add(btnHapusTrx);
        btnRowTrx.add(btnResetTrx);

        topTrx.add(gridTrx, BorderLayout.NORTH);
        topTrx.add(btnRowTrx, BorderLayout.CENTER);
        panelTransaksi.add(topTrx, BorderLayout.NORTH);

        String[] colTrx = {"ID", "Kode Sesi", "Template Bingkai", "Jml Cetakan", "Total Biaya (Rp)", "Status Pembayaran"};
        modelTransaksi = new DefaultTableModel(colTrx, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableTransaksi = new JTable(modelTransaksi);
        tableTransaksi.setRowHeight(24);
        panelTransaksi.add(new JScrollPane(tableTransaksi), BorderLayout.CENTER);

        // ================= 3. PANEL DASHBOARD ESTETIK =================
        JPanel panelDashboard = new JPanel(new BorderLayout(20, 22));
        panelDashboard.setBackground(new Color(244, 246, 249));
        panelDashboard.setBorder(new EmptyBorder(28, 30, 28, 30));

        // Header Atas Dashboard
        JPanel headerDash = new JPanel(new BorderLayout());
        headerDash.setOpaque(false);

        JPanel titleGroup = new JPanel();
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.setOpaque(false);

        JLabel lblJudulDash = new JLabel("Dashboard Administrator");
        lblJudulDash.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblJudulDash.setForeground(new Color(30, 41, 59));

        JLabel lblSubDash = new JLabel("Ringkasan operasional & performa transaksi Self-Service Photobooth");
        lblSubDash.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblSubDash.setForeground(new Color(100, 116, 139));

        titleGroup.add(lblJudulDash);
        titleGroup.add(Box.createRigidArea(new Dimension(0, 4)));
        titleGroup.add(lblSubDash);

        // Badge Status Sistem
        JPanel badgePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 6));
        badgePanel.setOpaque(false);
        JLabel lblStatusBadge = new JLabel("  ● Aktif  ");
        lblStatusBadge.setOpaque(true);
        lblStatusBadge.setBackground(new Color(220, 252, 231));
        lblStatusBadge.setForeground(new Color(22, 101, 52));
        lblStatusBadge.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblStatusBadge.setBorder(new CompoundBorder(
                new LineBorder(new Color(134, 239, 172), 1, true),
                new EmptyBorder(6, 10, 6, 10)
        ));
        badgePanel.add(lblStatusBadge);

        headerDash.add(titleGroup, BorderLayout.WEST);
        headerDash.add(badgePanel, BorderLayout.EAST);

        // Grid 3 Kartu Statistik Utama
        JPanel cardsGrid = new JPanel(new GridLayout(1, 3, 18, 0));
        cardsGrid.setOpaque(false);
        cardsGrid.setPreferredSize(new Dimension(0, 145));

        cardsGrid.add(createStatCard(
                "TOTAL SESI PHOTOBOOTH",
                lblAngkaSesi,
                "Seluruh sesi foto yang tercatat di sistem",
                new Color(37, 99, 235)
        ));
        cardsGrid.add(createStatCard(
                "TOTAL PENDAPATAN LUNAS",
                lblAngkaPendapatan,
                "Akumulasi transaksi berstatus Sudah Dibayar",
                new Color(16, 185, 129)
        ));
        cardsGrid.add(createStatCard(
                "KATALOG TEMPLATE BINGKAI",
                lblAngkaTemplate,
                "Variasi desain bingkai yang tersedia",
                new Color(124, 58, 237)
        ));

        // Panel Bawah: Akses Cepat & Informasi Sistem
        JPanel bottomCard = new JPanel(new BorderLayout(15, 15));
        bottomCard.setBackground(Color.WHITE);
        bottomCard.setBorder(new CompoundBorder(
                new LineBorder(new Color(226, 232, 240), 1, true),
                new EmptyBorder(22, 24, 22, 24)
        ));

        JPanel infoLeft = new JPanel();
        infoLeft.setLayout(new BoxLayout(infoLeft, BoxLayout.Y_AXIS));
        infoLeft.setOpaque(false);

        JLabel lblQuickTitle = new JLabel("Akses Cepat Operasional Studio");
        lblQuickTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblQuickTitle.setForeground(new Color(30, 41, 59));

        JLabel lblQuickDesc = new JLabel("Mulai pencatatan sesi pelanggan baru, kelola stok kertas bingkai, atau cetak laporan rekapitulasi.");
        lblQuickDesc.setFont(new Font("SansSerif", Font.PLAIN, 13));
        lblQuickDesc.setForeground(new Color(100, 116, 139));

        JPanel quickBtnGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        quickBtnGroup.setOpaque(false);
        quickBtnGroup.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnQuickTrx = new JButton("+ Catat Transaksi Baru");
        btnQuickTrx.setBackground(new Color(37, 99, 235));
        btnQuickTrx.setForeground(Color.WHITE);
        btnQuickTrx.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnQuickTrx.setFocusPainted(false);
        btnQuickTrx.setPreferredSize(new Dimension(180, 38));

        JButton btnQuickLap = new JButton("Pratinjau Laporan PDF");
        btnQuickLap.setBackground(new Color(30, 41, 59));
        btnQuickLap.setForeground(Color.WHITE);
        btnQuickLap.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnQuickLap.setFocusPainted(false);
        btnQuickLap.setPreferredSize(new Dimension(180, 38));

        quickBtnGroup.add(btnQuickTrx);
        quickBtnGroup.add(btnQuickLap);

        infoLeft.add(lblQuickTitle);
        infoLeft.add(Box.createRigidArea(new Dimension(0, 6)));
        infoLeft.add(lblQuickDesc);
        infoLeft.add(Box.createRigidArea(new Dimension(0, 18)));
        infoLeft.add(quickBtnGroup);

        bottomCard.add(infoLeft, BorderLayout.CENTER);

        JPanel centerDashContainer = new JPanel(new BorderLayout(0, 20));
        centerDashContainer.setOpaque(false);
        centerDashContainer.add(cardsGrid, BorderLayout.NORTH);
        centerDashContainer.add(bottomCard, BorderLayout.CENTER);

        panelDashboard.add(headerDash, BorderLayout.NORTH);
        panelDashboard.add(centerDashContainer, BorderLayout.CENTER);

        // ================= 4. PANEL LAPORAN (6 KOLOM + BUTTON CETAK) =================
        JPanel panelLaporan = new JPanel(new BorderLayout(10, 15));
        panelLaporan.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panelLaporan.setBackground(new Color(244, 246, 249));

        JPanel topLap = new JPanel(new BorderLayout());
        topLap.setOpaque(false);
        JLabel lblLap = new JLabel("RIWAYAT & LAPORAN TRANSAKSI SESI PHOTOBOOTH", SwingConstants.LEFT);
        lblLap.setFont(new Font("SansSerif", Font.BOLD, 15));

        JButton btnCetakJasper = new JButton("Cetak Laporan");
        btnCetakJasper.setFont(new Font("SansSerif", Font.BOLD, 12));
        btnCetakJasper.setBackground(new Color(44, 62, 80));
        btnCetakJasper.setForeground(Color.WHITE);
        btnCetakJasper.setFocusPainted(false);

        topLap.add(lblLap, BorderLayout.WEST);
        topLap.add(btnCetakJasper, BorderLayout.EAST);
        panelLaporan.add(topLap, BorderLayout.NORTH);

        String[] colLap = {"Kode Sesi", "Email", "Template Bingkai", "Jml Cetakan", "Waktu Sesi", "Total Biaya (Rp)"};
        modelLaporan = new DefaultTableModel(colLap, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tableLaporan = new JTable(modelLaporan);
        tableLaporan.setRowHeight(25);

        tableLaporan.getColumnModel().getColumn(0).setPreferredWidth(95);  // Kode Sesi
        tableLaporan.getColumnModel().getColumn(1).setPreferredWidth(155); // Email
        tableLaporan.getColumnModel().getColumn(2).setPreferredWidth(160); // Template Bingkai
        tableLaporan.getColumnModel().getColumn(3).setPreferredWidth(85);  // Jml Cetakan
        tableLaporan.getColumnModel().getColumn(4).setPreferredWidth(120); // Waktu Sesi
        tableLaporan.getColumnModel().getColumn(5).setPreferredWidth(110); // Total Biaya (Rp)

        panelLaporan.add(new JScrollPane(tableLaporan), BorderLayout.CENTER);

        // Daftarkan Panel (Dashboard diletakkan pertama agar jadi halaman awal)
        contentPanel.add(panelDashboard, "DASHBOARD");
        contentPanel.add(panelTemplate, "TEMPLATE");
        contentPanel.add(panelTransaksi, "TRANSAKSI");
        contentPanel.add(panelLaporan, "LAPORAN");
        add(contentPanel, BorderLayout.CENTER);

        // ================= EVENT NAVIGATION =================
        btnDashboard.addActionListener(e -> {
            updateStatistik();
            cardLayout.show(contentPanel, "DASHBOARD");
        });
        btnTemplate.addActionListener(e -> {
            loadDataTemplate();
            cardLayout.show(contentPanel, "TEMPLATE");
        });
        btnTransaksi.addActionListener(e -> {
            loadDataTemplate();
            loadDataTransaksi();
            generateKodeSesi();
            cardLayout.show(contentPanel, "TRANSAKSI");
        });
        btnLaporan.addActionListener(e -> {
            loadDataLaporan();
            cardLayout.show(contentPanel, "LAPORAN");
            cetakLaporanJasper();
        });
        btnQuickTrx.addActionListener(e -> {
            loadDataTemplate();
            loadDataTransaksi();
            generateKodeSesi();
            cardLayout.show(contentPanel, "TRANSAKSI");
        });
        btnQuickLap.addActionListener(e -> {
            loadDataLaporan();
            cardLayout.show(contentPanel, "LAPORAN");
            cetakLaporanJasper();
        });
        btnLogout.addActionListener(e -> {
            int ok = JOptionPane.showConfirmDialog(this, "Keluar dari halaman admin?", "Logout", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) {
                new LoginForm().setVisible(true);
                this.dispose();
            }
        });

        // ================= EVENT CRUD TEMPLATE =================
        tableTemplate.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = tableTemplate.getSelectedRow();
                if (r != -1) {
                    selectedTemplateId = Integer.parseInt(modelTemplate.getValueAt(r, 0).toString());
                    txtKodeTpl.setText(modelTemplate.getValueAt(r, 1).toString());
                    txtNamaTpl.setText(modelTemplate.getValueAt(r, 2).toString());
                    txtHargaTpl.setText(modelTemplate.getValueAt(r, 3).toString());
                    txtStokKertas.setText(modelTemplate.getValueAt(r, 4).toString());
                }
            }
        });

        btnTambahTpl.addActionListener(e -> tambahTemplate());
        btnUbahTpl.addActionListener(e -> ubahTemplate());
        btnHapusTpl.addActionListener(e -> hapusTemplate());
        btnBersihTpl.addActionListener(e -> bersihTemplate());

        // ================= EVENT CRUD TRANSAKSI =================
        tableTransaksi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int r = tableTransaksi.getSelectedRow();
                if (r != -1) {
                    selectedTransaksiId = Integer.parseInt(modelTransaksi.getValueAt(r, 0).toString());
                    txtKodeSesi.setText(modelTransaksi.getValueAt(r, 1).toString());
                    cmbStatusBayar.setSelectedItem(modelTransaksi.getValueAt(r, 5).toString());
                }
            }
        });

        btnSimpanTrx.addActionListener(e -> simpanTransaksi());
        btnUpdateStatus.addActionListener(e -> ubahStatusTransaksi());
        btnHapusTrx.addActionListener(e -> hapusTransaksi());
        btnResetTrx.addActionListener(e -> generateKodeSesi());
        btnCetakJasper.addActionListener(e -> cetakLaporanJasper());

        // Muat data awal & tampilkan Dashboard
        loadDataTemplate();
        loadDataTransaksi();
        loadDataLaporan();
        generateKodeSesi();
        updateStatistik();
        cardLayout.show(contentPanel, "DASHBOARD");
    }

    // Helper Pembuat Kartu Statistik Modern
    private JPanel createStatCard(String title, JLabel valueLabel, String subtitle, Color accentColor) {
        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(Color.WHITE);
        card.setBorder(new CompoundBorder(
                new CompoundBorder(
                        new LineBorder(new Color(226, 232, 240), 1, true),
                        new MatteBorder(0, 5, 0, 0, accentColor)
                ),
                new EmptyBorder(18, 20, 18, 20)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblTitle.setForeground(new Color(100, 116, 139));

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        valueLabel.setForeground(new Color(15, 23, 42));

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblSub.setForeground(new Color(148, 163, 184));

        card.add(lblTitle);
        card.add(Box.createRigidArea(new Dimension(0, 10)));
        card.add(valueLabel);
        card.add(Box.createVerticalGlue());
        card.add(lblSub);
        return card;
    }

    private JButton createSidebarButton(String text) {
        JButton btn = new JButton(text);
        btn.setMaximumSize(new Dimension(188, 44));
        btn.setPreferredSize(new Dimension(188, 44));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setFocusPainted(false);
        btn.setBackground(new Color(38, 44, 58));
        btn.setForeground(new Color(241, 245, 249));
        btn.setBorder(new LineBorder(new Color(51, 65, 85), 1, true));
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        return btn;
    }

    private void generateKodeSesi() {
        selectedTransaksiId = -1;
        txtKodeSesi.setText("SESI-" + (System.currentTimeMillis() % 100000));
        txtEmail.setText("");
        txtJumlahCetak.setText("1");
    }

    private void loadDataTemplate() {
        modelTemplate.setRowCount(0);
        cmbTemplate.removeAllItems();
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            List<TemplateFoto> list = session.createQuery("FROM TemplateFoto", TemplateFoto.class).list();
            for (TemplateFoto t : list) {
                modelTemplate.addRow(new Object[]{
                    t.getId(), t.getKodeTemplate(), t.getNamaTemplate(), t.getHargaPerCetak(), t.getStokKertas()
                });
                cmbTemplate.addItem(t.getNamaTemplate() + " - Rp " + t.getHargaPerCetak());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat template: " + ex.getMessage());
        }
    }

    private void tambahTemplate() {
        if (txtKodeTpl.getText().trim().isEmpty() || txtNamaTpl.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kode dan Nama Template wajib diisi!");
            return;
        }
        Transaction tx = null;
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            TemplateFoto t = new TemplateFoto();
            t.setKodeTemplate(txtKodeTpl.getText().trim());
            t.setNamaTemplate(txtNamaTpl.getText().trim());
            t.setHargaPerCetak(Integer.parseInt(txtHargaTpl.getText().trim()));
            t.setStokKertas(Integer.parseInt(txtStokKertas.getText().trim()));
            session.save(t);
            tx.commit();
            JOptionPane.showMessageDialog(this, "Template bingkai berhasil ditambahkan!");
            bersihTemplate();
            loadDataTemplate();
            updateStatistik();
        } catch (Exception ex) {
            if (tx != null) tx.rollback();
            JOptionPane.showMessageDialog(this, "Input tidak valid: " + ex.getMessage());
        }
    }

    private void ubahTemplate() {
        if (selectedTemplateId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris template di tabel terlebih dahulu!");
            return;
        }
        Transaction tx = null;
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            TemplateFoto t = session.get(TemplateFoto.class, selectedTemplateId);
            if (t != null) {
                t.setKodeTemplate(txtKodeTpl.getText().trim());
                t.setNamaTemplate(txtNamaTpl.getText().trim());
                t.setHargaPerCetak(Integer.parseInt(txtHargaTpl.getText().trim()));
                t.setStokKertas(Integer.parseInt(txtStokKertas.getText().trim()));
                session.update(t);
            }
            tx.commit();
            JOptionPane.showMessageDialog(this, "Template berhasil diperbarui!");
            bersihTemplate();
            loadDataTemplate();
        } catch (Exception ex) {
            if (tx != null) tx.rollback();
            JOptionPane.showMessageDialog(this, "Gagal ubah data: " + ex.getMessage());
        }
    }

    private void hapusTemplate() {
        if (selectedTemplateId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris template yang akan dihapus!");
            return;
        }
        Transaction tx = null;
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            TemplateFoto t = session.get(TemplateFoto.class, selectedTemplateId);
            if (t != null) session.delete(t);
            tx.commit();
            JOptionPane.showMessageDialog(this, "Template berhasil dihapus!");
            bersihTemplate();
            loadDataTemplate();
            updateStatistik();
        } catch (Exception ex) {
            if (tx != null) tx.rollback();
            JOptionPane.showMessageDialog(this, "Gagal hapus data: " + ex.getMessage());
        }
    }

    private void bersihTemplate() {
        selectedTemplateId = -1;
        txtKodeTpl.setText("");
        txtNamaTpl.setText("");
        txtHargaTpl.setText("");
        txtStokKertas.setText("");
        tableTemplate.clearSelection();
    }

    private void loadDataTransaksi() {
        modelTransaksi.setRowCount(0);
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            List<TransaksiSesi> list = session.createQuery("FROM TransaksiSesi", TransaksiSesi.class).list();
            for (TransaksiSesi tr : list) {
                modelTransaksi.addRow(new Object[]{
                    tr.getId(), tr.getKodeSesi(), tr.getNamaTemplate(),
                    tr.getJumlahCetakan(), tr.getTotalBiaya(), tr.getStatusPembayaran()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat transaksi: " + ex.getMessage());
        }
    }

    private void loadDataLaporan() {
        modelLaporan.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            List<TransaksiSesi> list = session.createQuery("FROM TransaksiSesi ORDER BY id DESC", TransaksiSesi.class).list();
            for (TransaksiSesi tr : list) {
                String emailTampil = (tr.getEmail() != null && !tr.getEmail().isEmpty()) ? tr.getEmail() : "-";
                String waktuTampil = (tr.getWaktuSesi() != null) ? sdf.format(tr.getWaktuSesi()) : "-";

                modelLaporan.addRow(new Object[]{
                    tr.getKodeSesi(),
                    emailTampil,
                    tr.getNamaTemplate(),
                    tr.getJumlahCetakan(),
                    waktuTampil,
                    tr.getTotalBiaya()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat laporan: " + ex.getMessage());
        }
    }

    private void simpanTransaksi() {
        if (cmbTemplate.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Belum ada template foto tersedia!");
            return;
        }
        try {
            int jml = Integer.parseInt(txtJumlahCetak.getText().trim());
            if (jml < 1 || jml > 10) {
                JOptionPane.showMessageDialog(this, "Jumlah cetakan harus antara 1 sampai 10 lembar!");
                return;
            }
            String pilihan = cmbTemplate.getSelectedItem().toString();
            String[] bagian = pilihan.split(" - Rp ");
            String namaTpl = bagian[0];
            int hargaSatuan = Integer.parseInt(bagian[1]);
            int totalBiaya = hargaSatuan * jml;

            Transaction tx = null;
            try (Session session = DBConnection.getSessionFactory().openSession()) {
                tx = session.beginTransaction();
                TransaksiSesi tr = new TransaksiSesi();
                tr.setKodeSesi(txtKodeSesi.getText().trim());
                tr.setEmail(txtEmail.getText().trim());
                tr.setNamaTemplate(namaTpl);
                tr.setJumlahCetakan(jml);
                tr.setTotalBiaya(totalBiaya);
                tr.setStatusPembayaran(cmbStatusBayar.getSelectedItem().toString());
                tr.setWaktuSesi(new Timestamp(System.currentTimeMillis()));
                session.save(tr);
                tx.commit();
                JOptionPane.showMessageDialog(this, "Transaksi Sesi Berhasil!\nTotal Biaya: Rp " + totalBiaya);
                loadDataTransaksi();
                loadDataLaporan();
                updateStatistik();
                generateKodeSesi();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah cetakan harus berupa angka!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan transaksi: " + ex.getMessage());
        }
    }

    private void ubahStatusTransaksi() {
        if (selectedTransaksiId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris transaksi di tabel terlebih dahulu!");
            return;
        }
        Transaction tx = null;
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            TransaksiSesi tr = session.get(TransaksiSesi.class, selectedTransaksiId);
            if (tr != null) {
                tr.setStatusPembayaran(cmbStatusBayar.getSelectedItem().toString());
                session.update(tr);
            }
            tx.commit();
            JOptionPane.showMessageDialog(this, "Status pembayaran berhasil diperbarui!");
            loadDataTransaksi();
            loadDataLaporan();
            updateStatistik();
        } catch (Exception ex) {
            if (tx != null) tx.rollback();
            JOptionPane.showMessageDialog(this, "Gagal memperbarui status: " + ex.getMessage());
        }
    }

    private void hapusTransaksi() {
        if (selectedTransaksiId == -1) {
            JOptionPane.showMessageDialog(this, "Pilih baris transaksi yang akan dihapus!");
            return;
        }
        Transaction tx = null;
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            TransaksiSesi tr = session.get(TransaksiSesi.class, selectedTransaksiId);
            if (tr != null) session.delete(tr);
            tx.commit();
            JOptionPane.showMessageDialog(this, "Riwayat transaksi dihapus!");
            loadDataTransaksi();
            loadDataLaporan();
            updateStatistik();
        } catch (Exception ex) {
            if (tx != null) tx.rollback();
            JOptionPane.showMessageDialog(this, "Gagal menghapus transaksi: " + ex.getMessage());
        }
    }

    private void updateStatistik() {
        loadDataTransaksi();
        loadDataTemplate();
        int totalSesi = modelTransaksi.getRowCount();
        int totalTemplate = modelTemplate.getRowCount();
        long totalPendapatan = 0;

        for (int i = 0; i < totalSesi; i++) {
            String status = modelTransaksi.getValueAt(i, 5).toString();
            if ("Sudah Dibayar".equalsIgnoreCase(status)) {
                totalPendapatan += Long.parseLong(modelTransaksi.getValueAt(i, 4).toString());
            }
        }

        NumberFormat rupiahFormat = NumberFormat.getInstance(new Locale("id", "ID"));
        lblAngkaSesi.setText(totalSesi + " Sesi");
        lblAngkaPendapatan.setText("Rp " + rupiahFormat.format(totalPendapatan));
        lblAngkaTemplate.setText(totalTemplate + " Template");
    }

    private void cetakLaporanJasper() {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.doWork(new Work() {
                @Override
                public void execute(Connection conn) {
                    try {
                        InputStream reportStream = getClass().getResourceAsStream("/LaporanPhotobooth.jrxml");
                        if (reportStream == null) {
                            reportStream = getClass().getResourceAsStream("/com/mycompany/cobamvc/LaporanPhotobooth.jrxml");
                        }
                        if (reportStream == null) {
                            File fileLokal = new File("src/main/java/com/mycompany/cobamvc/LaporanPhotobooth.jrxml");
                            if (fileLokal.exists()) {
                                reportStream = new FileInputStream(fileLokal);
                            }
                        }

                        if (reportStream == null) {
                            JOptionPane.showMessageDialog(MenuUtama.this, "File LaporanPhotobooth.jrxml tidak ditemukan!");
                            return;
                        }

                        JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
                        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, new HashMap<>(), conn);

                        JRViewer viewer = new JRViewer(jasperPrint);
                        JFrame frameLaporan = new JFrame("Laporan Transaksi Self-Service Photobooth");
                        frameLaporan.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
                        frameLaporan.setSize(900, 650);
                        frameLaporan.setLocationRelativeTo(null);
                        frameLaporan.getContentPane().add(viewer);
                        frameLaporan.setVisible(true);

                    } catch (Exception ex) {
                        ex.printStackTrace();
                        JOptionPane.showMessageDialog(MenuUtama.this, "Gagal memproses JasperReport: " + ex.getMessage());
                    }
                }
            });
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Gagal koneksi database laporan: " + ex.getMessage());
        }
    }
}