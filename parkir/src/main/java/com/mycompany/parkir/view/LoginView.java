package com.mycompany.parkir.view;

import com.mycompany.parkir.controller.LoginController;
import com.mycompany.parkir.util.Tema;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

// VIEW: jendela login (hanya tampilan, logikanya di LoginController)
public class LoginView extends JFrame {

    private final LoginController controller = new LoginController();
    private final JTextField txtUser = new JTextField();
    private final JPasswordField txtPass = new JPasswordField();
    private int percobaan = 0;

    public LoginView() {
        setTitle("Login Parkir");
        setSize(380, 380);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        // Header biru
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(Tema.BIRU);
        header.setBorder(new EmptyBorder(22, 20, 22, 20));
        JLabel judul = new JLabel("APLIKASI PARKIR", SwingConstants.CENTER);
        judul.setFont(Tema.FONT_JUDUL);
        judul.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Silakan login untuk melanjutkan", SwingConstants.CENTER);
        sub.setFont(Tema.FONT);
        sub.setForeground(Tema.BIRU_MUDA);
        header.add(judul);
        header.add(sub);

        // Form login
        Tema.gayaField(txtUser, 200);
        Tema.gayaField(txtPass, 200);
        JButton btnLogin = Tema.tombol("Login", Tema.BIRU);
        btnLogin.addActionListener(e -> prosesLogin());

        JPanel isi = new JPanel(new GridBagLayout());
        isi.setBackground(Color.WHITE);
        isi.setBorder(new EmptyBorder(20, 32, 24, 32));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(4, 0, 4, 0);
        c.gridy = 0;
        isi.add(Tema.label("Username"), c);
        c.gridy = 1;
        isi.add(txtUser, c);
        c.gridy = 2;
        isi.add(Tema.label("Password"), c);
        c.gridy = 3;
        isi.add(txtPass, c);
        c.gridy = 4;
        c.insets = new Insets(20, 0, 0, 0);
        isi.add(btnLogin, c);

        add(header, BorderLayout.NORTH);
        add(isi, BorderLayout.CENTER);

        getRootPane().setDefaultButton(btnLogin); // tekan Enter = klik Login
    }

    private void prosesLogin() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());

        if (controller.login(user, pass)) {
            dispose();
            new MainView(user).setVisible(true);
            return;
        }

        percobaan++;
        if (percobaan >= 3) {
            JOptionPane.showMessageDialog(this, "Gagal login 3 kali. Program ditutup.",
                    "Login Gagal", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
        JOptionPane.showMessageDialog(this,
                "Username atau password salah. (" + percobaan + "/3)",
                "Login Gagal", JOptionPane.ERROR_MESSAGE);
        txtPass.setText("");
    }
}
