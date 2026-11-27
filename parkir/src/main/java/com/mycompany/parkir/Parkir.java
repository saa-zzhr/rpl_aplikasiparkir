package com.mycompany.parkir;

import com.mycompany.parkir.util.Tema;
import com.mycompany.parkir.view.LoginView;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.SwingUtilities;

public class Parkir {

    // Referensi logger disimpan supaya pengaturan levelnya tidak hilang
    private static final Logger LOG_HIBERNATE = Logger.getLogger("org.hibernate");

    // Program utama: membuka jendela login
    public static void main(String[] args) {
        LOG_HIBERNATE.setLevel(Level.WARNING); // kurangi pesan log Hibernate di konsol
        Tema.terapkan();
        SwingUtilities.invokeLater(() -> new LoginView().setVisible(true));
    }
}
