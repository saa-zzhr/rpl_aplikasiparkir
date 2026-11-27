package com.mycompany.parkir.controller;

import com.mycompany.parkir.model.DataParkir;
import com.mycompany.parkir.util.Format;
import com.mycompany.parkir.util.HibernateUtil;
import java.io.InputStream;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.view.JasperViewer;
import org.hibernate.Session;
import org.hibernate.Transaction;

// CONTROLLER: logika parkir (masuk, keluar, tarif, struk) dan akses database lewat Hibernate
public class ParkirController {

    // Tarif per jam
    public static final int TARIF_MOTOR = 2000;
    public static final int TARIF_MOBIL = 5000;

    // Dilempar kalau input melanggar aturan (bukan error database), ditampilkan sebagai peringatan
    public static class AturanException extends RuntimeException {

        public AturanException(String pesan) {
            super(pesan);
        }
    }

    // ---------- KONEKSI ----------
    // Gagal (exception) kalau database tidak bisa dihubungi
    public void cekKoneksi() {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            s.createNativeQuery("select 1").getSingleResult();
        }
    }

    public void tutup() {
        HibernateUtil.shutdown();
    }

    // ---------- DATA PARKIR ----------
    // Semua data, yang terbaru di atas
    public List<DataParkir> semua() {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery("from DataParkir order by id desc", DataParkir.class).list();
        }
    }

    // ---------- KENDARAAN MASUK ----------
    public DataParkir masuk(String platInput, String jenis) {
        String plat = rapikan(platInput);
        if (plat.isEmpty()) {
            throw new AturanException("Plat nomor harus diisi.");
        }
        if (cariMasihParkir(plat) != null) {
            throw new AturanException("Kendaraan " + plat + " masih tercatat parkir.");
        }

        DataParkir d = new DataParkir();
        d.setPlatNomor(plat);
        d.setJenis(jenis);
        d.setJamMasuk(LocalDateTime.now().withNano(0));
        simpan(d);
        return d;
    }

    // ---------- KENDARAAN KELUAR ----------
    public DataParkir keluar(String platInput) {
        String plat = rapikan(platInput);
        if (plat.isEmpty()) {
            throw new AturanException("Isi plat nomor dulu, atau klik barisnya di tabel.");
        }
        DataParkir d = cariMasihParkir(plat);
        if (d == null) {
            throw new AturanException("Kendaraan " + plat + " tidak ditemukan / sudah keluar.");
        }

        LocalDateTime keluar = LocalDateTime.now().withNano(0);
        d.setJamKeluar(keluar);
        d.setTotalBayar(hitungTotal(d.getJenis(), hitungJam(d.getJamMasuk(), keluar)));
        simpan(d);
        return d;
    }

    // ---------- STRUK ----------
    // Transaksi terakhir yang sudah selesai untuk plat ini
    public DataParkir strukTerakhir(String platInput) {
        String plat = rapikan(platInput);
        if (plat.isEmpty()) {
            throw new AturanException("Isi plat nomor dulu, atau klik barisnya di tabel.");
        }
        DataParkir d;
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            d = s.createQuery(
                    "from DataParkir where platNomor = :plat and jamKeluar is not null order by id desc",
                    DataParkir.class)
                    .setParameter("plat", plat)
                    .setMaxResults(1)
                    .uniqueResult();
        }
        if (d == null) {
            throw new AturanException("Tidak ada transaksi selesai untuk plat " + plat + ".");
        }
        return d;
    }

    public String teksStruk(DataParkir d) {
        long jam = hitungJam(d.getJamMasuk(), d.getJamKeluar());
        int total = (d.getTotalBayar() == null) ? 0 : d.getTotalBayar();
        return "==============================\n"
                + "         STRUK PARKIR\n"
                + "==============================\n"
                + "No. Transaksi : " + String.format("P%04d", d.getId()) + "\n"
                + "Plat Nomor    : " + d.getPlatNomor() + "\n"
                + "Jenis         : " + d.getJenis() + "\n"
                + "Jam Masuk     : " + Format.waktu(d.getJamMasuk()) + "\n"
                + "Jam Keluar    : " + Format.waktu(d.getJamKeluar()) + "\n"
                + "Lama Parkir   : " + jam + " jam\n"
                + "------------------------------\n"
                + "TOTAL BAYAR   : " + Format.rupiah(total) + "\n"
                + "==============================\n"
                + "     Terima kasih, hati-hati\n";
    }

    // Tampilkan struk dari template Jaspersoft (struk.jrxml di folder resources)
    public void tampilkanStruk(DataParkir d) {
        try (InputStream template = getClass().getResourceAsStream("/struk.jrxml")) {
            if (template == null) {
                throw new AturanException("File struk.jrxml tidak ditemukan di folder resources.");
            }
            JasperReport laporan = JasperCompileManager.compileReport(template);

            Map<String, Object> isi = new HashMap<>();
            isi.put("noTransaksi", String.format("P%04d", d.getId()));
            isi.put("plat", d.getPlatNomor());
            isi.put("jenis", d.getJenis());
            isi.put("jamMasuk", Format.waktu(d.getJamMasuk()));
            isi.put("jamKeluar", Format.waktu(d.getJamKeluar()));
            isi.put("lamaParkir", hitungJam(d.getJamMasuk(), d.getJamKeluar()) + " jam");
            int total = (d.getTotalBayar() == null) ? 0 : d.getTotalBayar();
            isi.put("total", Format.rupiah(total));

            JasperPrint cetak = JasperFillManager.fillReport(laporan, isi, new JREmptyDataSource(1));
            JasperViewer.viewReport(cetak, false);
        } catch (JRException | java.io.IOException e) {
            throw new AturanException("Gagal membuat struk: " + pesanError(e));
        }
    }

    // ---------- TARIF ----------
    // Lama parkir dibulatkan ke atas, minimal 1 jam
    public long hitungJam(LocalDateTime masuk, LocalDateTime keluar) {
        long menit = Duration.between(masuk, keluar).toMinutes();
        long jam = (menit + 59) / 60;
        return Math.max(1, jam);
    }

    public int hitungTotal(String jenis, long jam) {
        int tarif = "Motor".equals(jenis) ? TARIF_MOTOR : TARIF_MOBIL;
        return (int) (jam * tarif);
    }

    // ---------- BANTUAN ----------
    private String rapikan(String plat) {
        return (plat == null) ? "" : plat.trim().toUpperCase();
    }

    // Kendaraan dengan plat ini yang masih parkir (belum keluar)
    private DataParkir cariMasihParkir(String plat) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            return s.createQuery(
                    "from DataParkir where platNomor = :plat and jamKeluar is null order by id desc",
                    DataParkir.class)
                    .setParameter("plat", plat)
                    .setMaxResults(1)
                    .uniqueResult();
        }
    }

    // Simpan data baru, atau perbarui data yang sudah ada
    private void simpan(DataParkir d) {
        try (Session s = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                s.saveOrUpdate(d);
                tx.commit();
            } catch (RuntimeException e) {
                tx.rollback();
                throw e;
            }
        }
    }

    // Pesan error yang paling dalam (penyebab aslinya)
    public static String pesanError(Throwable e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) {
            t = t.getCause();
        }
        String pesan = t.getMessage();
        return (pesan == null || pesan.isEmpty()) ? t.toString() : pesan;
    }
}
