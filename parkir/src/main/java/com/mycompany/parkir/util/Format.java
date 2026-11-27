package com.mycompany.parkir.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Bantuan untuk menampilkan waktu dan uang
public class Format {

    private static final DateTimeFormatter WAKTU = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    // Contoh: 06-11-2026 16:23
    public static String waktu(LocalDateTime t) {
        return t.format(WAKTU);
    }

    // Contoh: Rp2.000
    public static String rupiah(int nilai) {
        return "Rp" + String.format("%,d", nilai).replace(',', '.');
    }
}
