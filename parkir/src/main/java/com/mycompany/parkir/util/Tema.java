package com.mycompany.parkir.util;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

// Warna, font, dan gaya komponen yang dipakai di semua tampilan
public class Tema {

    public static final Color BIRU = new Color(31, 78, 121);
    public static final Color BIRU_MUDA = new Color(200, 222, 245);
    public static final Color HIJAU = new Color(34, 139, 84);
    public static final Color ORANYE = new Color(214, 108, 28);
    public static final Color LATAR = new Color(243, 245, 249);
    public static final Color GARIS = new Color(208, 214, 222);

    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_TEBAL = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_JUDUL = new Font("Segoe UI", Font.BOLD, 22);

    // Dipanggil sekali di awal program
    public static void terapkan() {
        UIManager.put("OptionPane.messageFont", FONT);
        UIManager.put("OptionPane.buttonFont", FONT);
    }

    // Tombol berwarna
    public static JButton tombol(String teks, Color warna) {
        JButton b = new JButton(teks);
        b.setFont(FONT_TEBAL);
        b.setBackground(warna);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(b.getPreferredSize().width + 24, 36));
        return b;
    }

    // Kotak isian dengan garis tipis
    public static void gayaField(JTextField f, int lebar) {
        f.setFont(FONT);
        f.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS), new EmptyBorder(4, 8, 4, 8)));
        f.setPreferredSize(new Dimension(lebar, 36));
    }

    public static JLabel label(String teks) {
        JLabel l = new JLabel(teks);
        l.setFont(FONT_TEBAL);
        l.setForeground(new Color(60, 66, 76));
        return l;
    }
}
