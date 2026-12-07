package com.senac.cinemacultural;

import com.senac.cinemacultural.view.CinemaWindow;
import javax.swing.SwingUtilities;

public final class CinemaCulturalApplication {
    private CinemaCulturalApplication() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new CinemaWindow().setVisible(true));
    }
}
