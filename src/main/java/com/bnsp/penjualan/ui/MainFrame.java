package com.bnsp.penjualan.ui;

import com.bnsp.penjualan.entity.*;
import com.bnsp.penjualan.service.SalesService;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableCellEditor;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@org.springframework.stereotype.Component
public class MainFrame extends JFrame {

    private final SalesService salesService;
    private JPanel cardPanel;
    private CardLayout cardLayout;
    private final Locale localeID = new Locale("in", "ID");
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
    
    // Modern Light Theme Palette
    private final Color PRIMARY = new Color(37, 99, 235);
    private final Color DANGER = new Color(239, 68, 68);
    private final Color SUCCESS = new Color(34, 197, 94);
    private final Color BG_LIGHT = new Color(248, 250, 252);
    private final Color CARD_BG = Color.WHITE;
    private final Color TEXT_MAIN = new Color(15, 23, 42);
    private final Color TEXT_MUTED = new Color(100, 116, 139);
    private final Color BORDER = new Color(226, 232, 240);

    public MainFrame(SalesService salesService) {
        this.salesService = salesService;
        initUI();
    }

    private void initUI() {
        FlatLightLaf.setup();
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 8);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.gridColor", BORDER);
        
        setTitle("TOKO BAROKAH JAYA ABADI");
        setSize(1100, 750);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_LIGHT);

        // Sidebar
        JPanel sidebar = createSidebar();
        
        // Content Area
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);
        cardPanel.setOpaque(false);
        cardPanel.setBorder(new EmptyBorder(30, 30, 30, 30));

        cardPanel.add(createDashboardPanel(), "DASHBOARD");
        
        // Modules
        cardPanel.add(createModulePanel("Daftar Konsumen", createKonsumenTablePanel(), createKonsumenForm()), "KONSUMEN");
        cardPanel.add(createModulePanel("Daftar Distributor", createDistributorTablePanel(), createDistributorForm()), "DISTRIBUTOR");
        cardPanel.add(createModulePanel("Stok Barang", createBarangTablePanel(), createBarangForm()), "BARANG");
        cardPanel.add(createModulePanel("Riwayat Transaksi", createTransaksiTablePanel(), createTransaksiForm()), "TRANSAKSI");

        root.add(sidebar, BorderLayout.WEST);
        root.add(cardPanel, BorderLayout.CENTER);
        
        add(root);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(Color.WHITE);
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, BORDER));

        JLabel logo = new JLabel("TOKO BAROKAH");
        logo.setFont(new Font("Inter", Font.BOLD, 20));
        logo.setForeground(PRIMARY);
        logo.setBorder(new EmptyBorder(40, 25, 5, 25));
        sidebar.add(logo);
        
        JLabel sub = new JLabel("JAYA ABADI");
        sub.setFont(new Font("Inter", Font.PLAIN, 12));
        sub.setForeground(TEXT_MUTED);
        sub.setBorder(new EmptyBorder(0, 25, 40, 25));
        sidebar.add(sub);

        String[][] menus = {
            {"Dashboard", "DASHBOARD"},
            {"Konsumen", "KONSUMEN"},
            {"Distributor", "DISTRIBUTOR"},
            {"Barang", "BARANG"},
            {"Transaksi", "TRANSAKSI"}
        };

        for (String[] m : menus) {
            JButton b = new JButton(m[0]);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
            b.setFocusPainted(false);
            b.setHorizontalAlignment(SwingConstants.LEFT);
            b.putClientProperty(FlatClientProperties.STYLE, "background: transparent; border: 0,25,0,25; foreground: #475569;");
            b.addActionListener(e -> {
                cardLayout.show(cardPanel, m[1]);
                if (m[1].equals("BARANG")) refreshDistributorCombo();
                if (m[1].equals("TRANSAKSI")) refreshTransaksiForms();
            });
            sidebar.add(b);
            sidebar.add(Box.createRigidArea(new Dimension(0, 5)));
        }

        return sidebar;
    }

    private JPanel createModulePanel(String title, JPanel tablePanel, JPanel formPanel) {
        JPanel panel = new JPanel(new BorderLayout(0, 25));
        panel.setOpaque(false);
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Inter", Font.BOLD, 26));
        lblTitle.setForeground(TEXT_MAIN);
        panel.add(lblTitle, BorderLayout.NORTH);
        JPanel wrapper = new JPanel(new BorderLayout(0, 25));
        wrapper.setOpaque(false);
        wrapper.add(formPanel, BorderLayout.NORTH);
        wrapper.add(tablePanel, BorderLayout.CENTER);
        panel.add(wrapper, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 40));
        panel.setOpaque(false);
        JPanel stats = new JPanel(new GridLayout(1, 4, 20, 0));
        stats.setOpaque(false);
        stats.add(createStatBox("Konsumen", String.valueOf(salesService.getAllKonsumen().size()), PRIMARY));
        stats.add(createStatBox("Distributor", String.valueOf(salesService.getAllDistributor().size()), SUCCESS));
        stats.add(createStatBox("Produk", String.valueOf(salesService.getAllBarang().size()), new Color(245, 158, 11)));
        stats.add(createStatBox("Transaksi", String.valueOf(salesService.getAllTransaksi().size()), new Color(99, 102, 241)));
        panel.add(stats, BorderLayout.NORTH);
        JPanel welcome = new JPanel(new GridBagLayout());
        welcome.setOpaque(false);
        JLabel lbl = new JLabel("Sistem Manajemen Penjualan");
        lbl.setFont(new Font("Inter", Font.BOLD, 32));
        lbl.setForeground(TEXT_MAIN);
        welcome.add(lbl);
        panel.add(welcome, BorderLayout.CENTER);
        return panel;
    }

    private JPanel createStatBox(String title, String val, Color accent) {
        JPanel box = new JPanel(new BorderLayout(10, 5));
        box.setBackground(CARD_BG);
        box.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER, 1), new EmptyBorder(20, 20, 20, 20)));
        JLabel t = new JLabel(title); t.setForeground(TEXT_MUTED); t.setFont(new Font("Inter", Font.PLAIN, 14));
        JLabel v = new JLabel(val); v.setForeground(accent); v.setFont(new Font("Inter", Font.BOLD, 28));
        box.add(t, BorderLayout.NORTH); box.add(v, BorderLayout.CENTER);
        return box;
    }

    private JScrollPane createTableScroll(DefaultTableModel model, JTable tableRef) {
        tableRef.setModel(model);
        tableRef.setRowHeight(45);
        tableRef.setIntercellSpacing(new Dimension(0, 1));
        tableRef.getTableHeader().setPreferredSize(new Dimension(0, 45));
        tableRef.getTableHeader().setBackground(BG_LIGHT);
        tableRef.getTableHeader().setFont(new Font("Inter", Font.BOLD, 12));
        TableCellRenderer headerRenderer = tableRef.getTableHeader().getDefaultRenderer();
        tableRef.getTableHeader().setDefaultRenderer(new TableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) headerRenderer.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(new EmptyBorder(0, 15, 0, 15));
                return lbl;
            }
        });
        tableRef.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                java.awt.Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 15, 0, 15));
                return c;
            }
        });
        JScrollPane scroll = new JScrollPane(tableRef);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    // --- Action Column Components ---
    class ActionPanelRenderer extends JPanel implements TableCellRenderer {
        private final JButton btnEdit = new JButton("✎");
        private final JButton btnDelete = new JButton("🗑");
        public ActionPanelRenderer() {
            setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5)); setOpaque(true);
            btnEdit.setBackground(PRIMARY); btnEdit.setForeground(Color.WHITE);
            btnDelete.setBackground(DANGER); btnDelete.setForeground(Color.WHITE);
            btnEdit.setPreferredSize(new Dimension(30, 30)); btnDelete.setPreferredSize(new Dimension(30, 30));
            add(btnEdit); add(btnDelete);
        }
        @Override public java.awt.Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            setBackground(isSelected ? table.getSelectionBackground() : table.getBackground());
            return this;
        }
    }

    abstract class ActionPanelEditor extends AbstractCellEditor implements TableCellEditor {
        protected final JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 5));
        protected final JButton btnEdit = new JButton("✎");
        protected final JButton btnDelete = new JButton("🗑");
        protected Object currentValue;
        public ActionPanelEditor() {
            btnEdit.setBackground(PRIMARY); btnEdit.setForeground(Color.WHITE);
            btnDelete.setBackground(DANGER); btnDelete.setForeground(Color.WHITE);
            btnEdit.setPreferredSize(new Dimension(30, 30)); btnDelete.setPreferredSize(new Dimension(30, 30));
            btnEdit.addActionListener(e -> { Long id = (Long) currentValue; fireEditingStopped(); SwingUtilities.invokeLater(() -> onEdit(id)); });
            btnDelete.addActionListener(e -> { Long id = (Long) currentValue; fireEditingStopped(); SwingUtilities.invokeLater(() -> onDelete(id)); });
            panel.add(btnEdit); panel.add(btnDelete);
        }
        public abstract void onEdit(Long id);
        public abstract void onDelete(Long id);
        @Override public java.awt.Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
            currentValue = value; panel.setBackground(table.getSelectionBackground()); return panel;
        }
        @Override public Object getCellEditorValue() { return currentValue; }
    }

    // --- Konsumen Module ---
    private final JTable tblKonsumen = new JTable();
    private Long selectedKonsumenId = null;
    private final DefaultTableModel konsumenModel = new DefaultTableModel(new String[]{"No.", "Nama", "Telepon", "Email", "Aksi"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return column == 4; }
    };
    private JTextField konsumenNameField, konsumenPhoneField, konsumenEmailField;
    private JButton btnKonsumenSave;

    private JPanel createKonsumenTablePanel() {
        JScrollPane scroll = createTableScroll(konsumenModel, tblKonsumen);
        refreshKonsumen();
        tblKonsumen.getColumnModel().getColumn(4).setCellRenderer(new ActionPanelRenderer());
        tblKonsumen.getColumnModel().getColumn(4).setCellEditor(new ActionPanelEditor() {
            @Override public void onEdit(Long id) { handleEditKonsumen(id); }
            @Override public void onDelete(Long id) { handleDeleteKonsumen(id); }
        });
        JPanel p = new JPanel(new BorderLayout()); p.add(scroll); return p;
    }
    private void refreshKonsumen() {
        konsumenModel.setRowCount(0);
        java.util.List<Konsumen> list = salesService.getAllKonsumen();
        for (int i = 0; i < list.size(); i++) {
            Konsumen k = list.get(i);
            konsumenModel.addRow(new Object[]{i + 1, k.getNama(), k.getTelepon(), k.getEmail(), k.getId()});
        }
    }
    private void handleEditKonsumen(Long id) {
        Konsumen k = salesService.getKonsumenById(id);
        if (k != null) {
            selectedKonsumenId = id;
            konsumenNameField.setText(k.getNama()); konsumenPhoneField.setText(k.getTelepon()); konsumenEmailField.setText(k.getEmail());
            btnKonsumenSave.setText("Update"); tblKonsumen.clearSelection();
        }
    }
    private void handleDeleteKonsumen(Long id) {
        if (salesService.isKonsumenInTransaksi(id)) { showWarning("Konsumen sudah bertransaksi, tidak bisa dihapus!"); return; }
        if (JOptionPane.showConfirmDialog(this, "Hapus konsumen?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            salesService.deleteKonsumen(id); refreshKonsumen(); handleCancelKonsumen();
        }
    }
    private JPanel createKonsumenForm() {
        JPanel f = new JPanel(new GridLayout(1, 4, 10, 0)); f.setOpaque(false);
        konsumenNameField = new JTextField(); konsumenNameField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nama");
        konsumenPhoneField = new JTextField(); konsumenPhoneField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Telepon");
        konsumenEmailField = new JTextField(); konsumenEmailField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Email");
        btnKonsumenSave = new JButton("Simpan"); btnKonsumenSave.setBackground(PRIMARY); btnKonsumenSave.setForeground(Color.WHITE);
        JButton btnClear = new JButton("Batal"); btnClear.setBackground(Color.GRAY); btnClear.setForeground(Color.WHITE);
        btnKonsumenSave.addActionListener(e -> {
            String n = konsumenNameField.getText().trim(), t = konsumenPhoneField.getText().trim(), m = konsumenEmailField.getText().trim();
            if (n.isEmpty() || t.isEmpty() || m.isEmpty()) { showWarning("Wajib diisi!"); return; }
            Konsumen k = (selectedKonsumenId == null) ? new Konsumen() : salesService.getKonsumenById(selectedKonsumenId);
            k.setNama(n); k.setTelepon(t); k.setEmail(m);
            salesService.saveKonsumen(k); refreshKonsumen(); handleCancelKonsumen();
            JOptionPane.showMessageDialog(this, "Data Berhasil Disimpan!");
        });
        btnClear.addActionListener(e -> handleCancelKonsumen());
        f.add(konsumenNameField); f.add(konsumenPhoneField); f.add(konsumenEmailField); 
        JPanel bw = new JPanel(new GridLayout(1, 2, 5, 0)); bw.setOpaque(false); bw.add(btnKonsumenSave); bw.add(btnClear); f.add(bw);
        return f;
    }
    private void handleCancelKonsumen() {
        selectedKonsumenId = null; konsumenNameField.setText(""); konsumenPhoneField.setText(""); konsumenEmailField.setText("");
        btnKonsumenSave.setText("Simpan"); if (tblKonsumen.isEditing()) tblKonsumen.getCellEditor().stopCellEditing(); tblKonsumen.clearSelection();
    }

    // --- Distributor Module ---
    private final JTable tblDistributor = new JTable();
    private Long selectedDistributorId = null;
    private final DefaultTableModel distributorModel = new DefaultTableModel(new String[]{"No.", "Perusahaan", "Kontak", "Aksi"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return column == 3; }
    };
    private JTextField distributorNameField, distributorContactField;
    private JButton btnDistributorSave;

    private JPanel createDistributorTablePanel() {
        JScrollPane scroll = createTableScroll(distributorModel, tblDistributor);
        refreshDistributor();
        tblDistributor.getColumnModel().getColumn(3).setCellRenderer(new ActionPanelRenderer());
        tblDistributor.getColumnModel().getColumn(3).setCellEditor(new ActionPanelEditor() {
            @Override public void onEdit(Long id) { handleEditDistributor(id); }
            @Override public void onDelete(Long id) { handleDeleteDistributor(id); }
        });
        JPanel p = new JPanel(new BorderLayout()); p.add(scroll); return p;
    }
    private void refreshDistributor() {
        distributorModel.setRowCount(0);
        java.util.List<Distributor> list = salesService.getAllDistributor();
        for (int i = 0; i < list.size(); i++) {
            Distributor d = list.get(i);
            distributorModel.addRow(new Object[]{i + 1, d.getNamaPerusahaan(), d.getKontakPerson(), d.getId()});
        }
    }
    private void handleEditDistributor(Long id) {
        Distributor d = salesService.getDistributorById(id);
        if (d != null) {
            selectedDistributorId = id; distributorNameField.setText(d.getNamaPerusahaan()); distributorContactField.setText(d.getKontakPerson());
            btnDistributorSave.setText("Update"); tblDistributor.clearSelection();
        }
    }
    private void handleDeleteDistributor(Long id) {
        if (salesService.isDistributorInBarang(id)) { showWarning("Distributor memasok barang, tidak bisa dihapus!"); return; }
        if (JOptionPane.showConfirmDialog(this, "Hapus distributor?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            salesService.deleteDistributor(id); refreshDistributor(); handleCancelDistributor();
        }
    }
    private JPanel createDistributorForm() {
        JPanel f = new JPanel(new GridLayout(1, 3, 10, 0)); f.setOpaque(false);
        distributorNameField = new JTextField(); distributorNameField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Perusahaan");
        distributorContactField = new JTextField(); distributorContactField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Kontak");
        btnDistributorSave = new JButton("Simpan"); btnDistributorSave.setBackground(PRIMARY); btnDistributorSave.setForeground(Color.WHITE);
        JButton btnClear = new JButton("Batal"); btnClear.setBackground(Color.GRAY); btnClear.setForeground(Color.WHITE);
        btnDistributorSave.addActionListener(e -> {
            String n = distributorNameField.getText().trim(), c = distributorContactField.getText().trim();
            if (n.isEmpty() || c.isEmpty()) { showWarning("Wajib diisi!"); return; }
            Distributor d = (selectedDistributorId == null) ? new Distributor() : salesService.getDistributorById(selectedDistributorId);
            d.setNamaPerusahaan(n); d.setKontakPerson(c);
            salesService.saveDistributor(d); refreshDistributor(); handleCancelDistributor();
            JOptionPane.showMessageDialog(this, "Data Berhasil Disimpan!");
        });
        btnClear.addActionListener(e -> handleCancelDistributor());
        f.add(distributorNameField); f.add(distributorContactField);
        JPanel bw = new JPanel(new GridLayout(1, 2, 5, 0)); bw.setOpaque(false); bw.add(btnDistributorSave); bw.add(btnClear); f.add(bw);
        return f;
    }
    private void handleCancelDistributor() {
        selectedDistributorId = null; distributorNameField.setText(""); distributorContactField.setText("");
        btnDistributorSave.setText("Simpan"); if (tblDistributor.isEditing()) tblDistributor.getCellEditor().stopCellEditing(); tblDistributor.clearSelection();
    }

    // --- Barang Module ---
    private final JTable tblBarang = new JTable();
    private Long selectedBarangId = null;
    private final DefaultTableModel barangModel = new DefaultTableModel(new String[]{"No.", "Nama", "Distributor", "Harga", "Stok", "Aksi"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return column == 5; }
    };
    private JTextField barangNameField, barangPriceField, barangStockField;
    private JComboBox<Distributor> barangDistributorCombo;
    private JButton btnBarangSave;

    private JPanel createBarangTablePanel() {
        JScrollPane scroll = createTableScroll(barangModel, tblBarang);
        refreshBarang();
        tblBarang.getColumnModel().getColumn(5).setCellRenderer(new ActionPanelRenderer());
        tblBarang.getColumnModel().getColumn(5).setCellEditor(new ActionPanelEditor() {
            @Override public void onEdit(Long id) { handleEditBarang(id); }
            @Override public void onDelete(Long id) { handleDeleteBarang(id); }
        });
        JPanel p = new JPanel(new BorderLayout()); p.add(scroll); return p;
    }
    private void refreshBarang() {
        barangModel.setRowCount(0);
        java.util.List<Barang> list = salesService.getAllBarang();
        for (int i = 0; i < list.size(); i++) {
            Barang b = list.get(i);
            String distName = (b.getDistributor() != null) ? b.getDistributor().getNamaPerusahaan() : "-";
            barangModel.addRow(new Object[]{i + 1, b.getNamaBarang(), distName, formatRupiah(b.getHarga()), b.getStok(), b.getId()});
        }
    }
    private void handleEditBarang(Long id) {
        Barang b = salesService.getBarangById(id);
        if (b != null) {
            selectedBarangId = id;
            barangNameField.setText(b.getNamaBarang());
            barangPriceField.setText(String.valueOf(b.getHarga().longValue()));
            barangStockField.setText(String.valueOf(b.getStok()));
            if (b.getDistributor() != null) {
                for (int i = 0; i < barangDistributorCombo.getItemCount(); i++) {
                    if (barangDistributorCombo.getItemAt(i).getId().equals(b.getDistributor().getId())) {
                        barangDistributorCombo.setSelectedIndex(i); break;
                    }
                }
            }
            btnBarangSave.setText("Update"); tblBarang.clearSelection();
        }
    }
    private void handleDeleteBarang(Long id) {
        if (salesService.isBarangInTransaksi(id)) { showWarning("Barang sudah pernah terjual, tidak bisa dihapus!"); return; }
        if (JOptionPane.showConfirmDialog(this, "Hapus barang?", "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            salesService.deleteBarang(id); refreshBarang(); handleCancelBarang();
        }
    }
    private JPanel createBarangForm() {
        JPanel f = new JPanel(new GridLayout(1, 5, 10, 0)); f.setOpaque(false);
        barangNameField = new JTextField(); barangNameField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nama Barang");
        barangPriceField = new JTextField(); barangPriceField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Harga");
        addRupiahFormat(barangPriceField);
        barangStockField = new JTextField(); barangStockField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Stok");
        barangDistributorCombo = new JComboBox<>(); refreshDistributorCombo();
        btnBarangSave = new JButton("Simpan"); btnBarangSave.setBackground(PRIMARY); btnBarangSave.setForeground(Color.WHITE);
        JButton btnClear = new JButton("Batal"); btnClear.setBackground(Color.GRAY); btnClear.setForeground(Color.WHITE);
        btnBarangSave.addActionListener(e -> {
            String n = barangNameField.getText().trim(), h = barangPriceField.getText().replaceAll("[^\\d]", ""), s = barangStockField.getText().trim();
            if (n.isEmpty() || h.isEmpty() || s.isEmpty()) { showWarning("Wajib diisi!"); return; }
            Barang b = (selectedBarangId == null) ? new Barang() : salesService.getBarangById(selectedBarangId);
            b.setNamaBarang(n); b.setHarga(new BigDecimal(h)); b.setStok(Integer.parseInt(s));
            b.setDistributor((Distributor) barangDistributorCombo.getSelectedItem());
            salesService.saveBarang(b); refreshBarang(); handleCancelBarang();
            JOptionPane.showMessageDialog(this, "Data Berhasil Disimpan!");
        });
        btnClear.addActionListener(e -> handleCancelBarang());
        f.add(barangNameField); f.add(barangDistributorCombo); f.add(barangPriceField); f.add(barangStockField);
        JPanel bw = new JPanel(new GridLayout(1, 2, 5, 0)); bw.setOpaque(false); bw.add(btnBarangSave); bw.add(btnClear); f.add(bw);
        return f;
    }
    private void refreshDistributorCombo() {
        if (barangDistributorCombo == null) return;
        barangDistributorCombo.removeAllItems();
        for (Distributor d : salesService.getAllDistributor()) barangDistributorCombo.addItem(d);
    }
    private void handleCancelBarang() {
        selectedBarangId = null; barangNameField.setText(""); barangPriceField.setText(""); barangStockField.setText("");
        btnBarangSave.setText("Simpan"); if (tblBarang.isEditing()) tblBarang.getCellEditor().stopCellEditing(); tblBarang.clearSelection();
    }

    // --- Transaksi Module ---
    private final JTable tblTransaksi = new JTable();
    private final DefaultTableModel transaksiModel = new DefaultTableModel(new String[]{"No.", "Tanggal", "Konsumen", "Barang", "Jumlah", "Total"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private JComboBox<Konsumen> transKonsumenCombo;
    private JComboBox<Barang> transBarangCombo;
    private JTextField transQtyField;

    private JPanel createTransaksiTablePanel() {
        JScrollPane scroll = createTableScroll(transaksiModel, tblTransaksi);
        refreshTransaksi();
        JPanel p = new JPanel(new BorderLayout()); p.add(scroll); return p;
    }
    private void refreshTransaksi() {
        transaksiModel.setRowCount(0);
        java.util.List<TransaksiPenjualan> list = salesService.getAllTransaksi();
        for (int i = 0; i < list.size(); i++) {
            TransaksiPenjualan t = list.get(i);
            String tgl = (t.getTanggal() != null) ? t.getTanggal().format(dateFormatter) : "-";
            transaksiModel.addRow(new Object[]{i+1, tgl, t.getKonsumen().getNama(), t.getBarang().getNamaBarang(), t.getJumlah(), formatRupiah(t.getTotalHarga())});
        }
    }
    private JPanel createTransaksiForm() {
        JPanel f = new JPanel(new GridLayout(1, 4, 10, 0)); f.setOpaque(false);
        transKonsumenCombo = new JComboBox<>(); transBarangCombo = new JComboBox<>();
        refreshTransaksiForms();
        transQtyField = new JTextField(); transQtyField.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Qty");
        JButton btn = new JButton("Simpan Transaksi"); btn.setBackground(new Color(16, 185, 129)); btn.setForeground(Color.WHITE);
        btn.addActionListener(e -> {
            try {
                TransaksiPenjualan t = new TransaksiPenjualan();
                t.setKonsumen((Konsumen) transKonsumenCombo.getSelectedItem());
                t.setBarang((Barang) transBarangCombo.getSelectedItem());
                t.setJumlah(Integer.parseInt(transQtyField.getText()));
                salesService.saveTransaksi(t); refreshTransaksi(); refreshBarang(); transQtyField.setText("");
                JOptionPane.showMessageDialog(this, "Transaksi Berhasil!");
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
        });
        f.add(transKonsumenCombo); f.add(transBarangCombo); f.add(transQtyField); f.add(btn);
        return f;
    }
    private void refreshTransaksiForms() {
        if (transKonsumenCombo == null || transBarangCombo == null) return;
        transKonsumenCombo.removeAllItems(); for (Konsumen k : salesService.getAllKonsumen()) transKonsumenCombo.addItem(k);
        transBarangCombo.removeAllItems(); for (Barang b : salesService.getAllBarang()) transBarangCombo.addItem(b);
    }

    private String formatRupiah(BigDecimal amount) {
        if (amount == null) return "Rp 0";
        return NumberFormat.getCurrencyInstance(localeID).format(amount);
    }
    private void addRupiahFormat(JTextField f) {
        f.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                String s = f.getText().replaceAll("[^\\d]", ""); if (s.isEmpty()) return;
                try { f.setText(NumberFormat.getNumberInstance(localeID).format(Double.parseDouble(s))); } catch (Exception ex) {}
            }
        });
    }
    private void showWarning(String msg) { JOptionPane.showMessageDialog(this, msg, "Peringatan", JOptionPane.WARNING_MESSAGE); }
}
