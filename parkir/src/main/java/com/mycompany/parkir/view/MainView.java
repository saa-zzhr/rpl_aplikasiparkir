package com.mycompany.parkir.view;

import com.mycompany.parkir.controller.ParkirController;
import com.mycompany.parkir.model.DataParkir;
import com.mycompany.parkir.util.Format;
import com.mycompany.parkir.util.Tema;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

// VIEW: jendela utama (hanya tampilan, logikanya di ParkirController)
public class MainView extends JFrame {

    private final ParkirController controller = new ParkirController();
    private final String petugas;

    private final JTextField txtPlat = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"Motor", "Mobil"});
    private final JLabel lblStatus = new JLabel(" ");
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID", "Plat Nomor", "Jenis", "Jam Masuk", "Jam Keluar", "Total Bayar"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tabel = new JTable(model);

    public MainView(String petugas) {
        this.petugas = petugas;

        // Konek ke database (lewat Hibernate) dulu
        try {
            controller.cekKoneksi();
        } catch (RuntimeException e) {
            JOptionPane.showMessageDialog(null,
                    "Gagal konek database:\n" + ParkirController.pesanError(e),
                    "Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        setTitle("Aplikasi Parkir");
        setSize(900, 600);
        setMinimumSize(new Dimension(800, 480));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Tema.LATAR);
        setLayout(new BorderLayout());

        // Tutup koneksi saat jendela ditutup
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controller.tutup();
            }
        });

        add(buatHeader(), BorderLayout.NORTH);
        add(buatIsi(), BorderLayout.CENTER);

        lblStatus.setFont(Tema.FONT);
        lblStatus.setForeground(new Color(80, 86, 96));
        lblStatus.setBorder(new EmptyBorder(6, 24, 10, 24));
        add(lblStatus, BorderLayout.SOUTH);

        muatData();
    }

    // ---------- TAMPILAN ----------
    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Tema.BIRU);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel judul = new JLabel("APLIKASI PARKIR");
        judul.setFont(Tema.FONT_JUDUL);
        judul.setForeground(Color.WHITE);

        JLabel lblPetugas = new JLabel("Petugas: " + petugas);
        lblPetugas.setFont(Tema.FONT);
        lblPetugas.setForeground(Tema.BIRU_MUDA);

        header.add(judul, BorderLayout.WEST);
        header.add(lblPetugas, BorderLayout.EAST);
        return header;
    }

    private JPanel buatIsi() {
        // Kartu input kendaraan
        Tema.gayaField(txtPlat, 170);
        txtPlat.addActionListener(e -> kendaraanMasuk()); // Enter = Masuk

        cmbJenis.setFont(Tema.FONT);
        cmbJenis.setPreferredSize(new Dimension(110, 36));
        cmbJenis.setBackground(Color.WHITE);

        JButton btnMasuk = Tema.tombol("Masuk", Tema.HIJAU);
        btnMasuk.addActionListener(e -> kendaraanMasuk());

        JButton btnKeluar = Tema.tombol("Keluar", Tema.ORANYE);
        btnKeluar.addActionListener(e -> kendaraanKeluar());

        JButton btnStruk = Tema.tombol("Cetak Struk", Tema.BIRU);
        btnStruk.addActionListener(e -> cetakStruk());

        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        form.setBackground(Color.WHITE);
        form.setBorder(kartu("Input Kendaraan"));
        form.add(Tema.label("Plat Nomor"));
        form.add(txtPlat);
        form.add(Tema.label("Jenis"));
        form.add(cmbJenis);
        form.add(btnMasuk);
        form.add(btnKeluar);
        form.add(btnStruk);

        // Kartu tabel data parkir
        aturTabel();
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);

        JPanel panelTabel = new JPanel(new BorderLayout());
        panelTabel.setBackground(Color.WHITE);
        panelTabel.setBorder(kartu("Data Parkir"));
        panelTabel.add(scroll, BorderLayout.CENTER);

        JPanel isi = new JPanel(new BorderLayout(0, 14));
        isi.setBackground(Tema.LATAR);
        isi.setBorder(new EmptyBorder(18, 24, 6, 24));
        isi.add(form, BorderLayout.NORTH);
        isi.add(panelTabel, BorderLayout.CENTER);
        return isi;
    }

    private TitledBorder kartu(String judul) {
        TitledBorder tb = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Tema.GARIS), " " + judul + " ");
        tb.setTitleFont(Tema.FONT_TEBAL);
        tb.setTitleColor(Tema.BIRU);
        return tb;
    }

    private void aturTabel() {
        tabel.setFont(Tema.FONT);
        tabel.setRowHeight(30);
        tabel.setShowVerticalLines(false);
        tabel.setGridColor(new Color(228, 232, 238));
        tabel.setSelectionBackground(Tema.BIRU_MUDA);
        tabel.setSelectionForeground(Color.BLACK);
        tabel.setFillsViewportHeight(true);

        // Header tabel
        DefaultTableCellRenderer hr = new DefaultTableCellRenderer();
        hr.setBackground(Tema.BIRU);
        hr.setForeground(Color.WHITE);
        hr.setFont(Tema.FONT_TEBAL);
        hr.setHorizontalAlignment(SwingConstants.CENTER);
        hr.setOpaque(true);
        JTableHeader th = tabel.getTableHeader();
        th.setDefaultRenderer(hr);
        th.setPreferredSize(new Dimension(0, 34));
        th.setReorderingAllowed(false);

        // Isi tabel: baris selang-seling, kendaraan yang masih parkir berwarna hijau
        tabel.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v,
                    boolean isSel, boolean hasFocus, int row, int col) {
                super.getTableCellRendererComponent(t, v, isSel, false, row, col);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (col == 0) {
                    setHorizontalAlignment(SwingConstants.CENTER);
                } else if (col == 5) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                if (!isSel) {
                    setBackground(row % 2 == 0 ? Color.WHITE : new Color(245, 248, 252));
                    boolean masihParkir = "-".equals(String.valueOf(t.getValueAt(row, 4)));
                    setForeground(masihParkir ? new Color(20, 120, 60) : Color.BLACK);
                }
                return this;
            }
        });

        tabel.getColumnModel().getColumn(0).setPreferredWidth(50);
        tabel.getColumnModel().getColumn(1).setPreferredWidth(130);
        tabel.getColumnModel().getColumn(2).setPreferredWidth(90);
        tabel.getColumnModel().getColumn(3).setPreferredWidth(170);
        tabel.getColumnModel().getColumn(4).setPreferredWidth(170);
        tabel.getColumnModel().getColumn(5).setPreferredWidth(120);

        // Klik baris tabel = plat nomor terisi otomatis
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int baris = tabel.getSelectedRow();
            if (!e.getValueIsAdjusting() && baris >= 0) {
                txtPlat.setText(model.getValueAt(baris, 1).toString());
            }
        });
    }

    // ---------- DATA PARKIR (tabel) ----------
    private void muatData() {
        model.setRowCount(0);
        int total = 0;
        int masihParkir = 0;
        try {
            for (DataParkir d : controller.semua()) {
                total++;
                boolean belumKeluar = (d.getJamKeluar() == null);
                if (belumKeluar) {
                    masihParkir++;
                }
                model.addRow(new Object[]{
                    d.getId(),
                    d.getPlatNomor(),
                    d.getJenis(),
                    Format.waktu(d.getJamMasuk()),
                    belumKeluar ? "-" : Format.waktu(d.getJamKeluar()),
                    belumKeluar ? "-" : Format.rupiah(d.getTotalBayar() == null ? 0 : d.getTotalBayar())
                });
            }
        } catch (RuntimeException e) {
            tampilError(e);
        }
        lblStatus.setText("Sedang parkir: " + masihParkir + " kendaraan   |   Total data: " + total);
    }

    // ---------- TOMBOL MASUK ----------
    private void kendaraanMasuk() {
        try {
            DataParkir d = controller.masuk(txtPlat.getText(), cmbJenis.getSelectedItem().toString());
            JOptionPane.showMessageDialog(this,
                    d.getPlatNomor() + " (" + d.getJenis() + ") masuk pukul " + Format.waktu(d.getJamMasuk()),
                    "Kendaraan Masuk", JOptionPane.INFORMATION_MESSAGE);
            kosongkanPlat();
            muatData();
        } catch (ParkirController.AturanException e) {
            peringatan(e.getMessage());
        } catch (RuntimeException e) {
            tampilError(e);
        }
    }

    // ---------- TOMBOL KELUAR ----------
    private void kendaraanKeluar() {
        try {
            DataParkir d = controller.keluar(txtPlat.getText());
            long jam = controller.hitungJam(d.getJamMasuk(), d.getJamKeluar());
            JOptionPane.showMessageDialog(this,
                    "Plat        : " + d.getPlatNomor() + " (" + d.getJenis() + ")\n"
                    + "Masuk       : " + Format.waktu(d.getJamMasuk()) + "\n"
                    + "Keluar      : " + Format.waktu(d.getJamKeluar()) + "\n"
                    + "Lama parkir : " + jam + " jam\n"
                    + "Total bayar : " + Format.rupiah(d.getTotalBayar()),
                    "Kendaraan Keluar", JOptionPane.INFORMATION_MESSAGE);
            kosongkanPlat();
            muatData();
        } catch (ParkirController.AturanException e) {
            peringatan(e.getMessage());
        } catch (RuntimeException e) {
            tampilError(e);
        }
    }

    // ---------- TOMBOL CETAK STRUK ----------
    private void cetakStruk() {
        try {
            DataParkir d = controller.strukTerakhir(txtPlat.getText());

            controller.tampilkanStruk(d);
            kosongkanPlat();
        } catch (ParkirController.AturanException e) {
            peringatan(e.getMessage());
        } catch (RuntimeException e) {
            tampilError(e);
        }
    }

    // ---------- BANTUAN ----------
    // Kosongkan kotak plat nomor supaya bisa langsung input plat baru
    private void kosongkanPlat() {
        txtPlat.setText("");
        tabel.clearSelection();
        txtPlat.requestFocusInWindow();
    }

    private void peringatan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Perhatian", JOptionPane.WARNING_MESSAGE);
    }

    private void tampilError(RuntimeException e) {
        JOptionPane.showMessageDialog(this,
                "Terjadi kesalahan database:\n" + ParkirController.pesanError(e),
                "Error", JOptionPane.ERROR_MESSAGE);
    }
}
