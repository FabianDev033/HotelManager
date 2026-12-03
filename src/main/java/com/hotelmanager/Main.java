package com.hotelmanager;

import com.hotelmanager.view.MainView;
import com.hotelmanager.view.theme.HotelTheme;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception exception) {
                // Swing conserva su apariencia predeterminada si no puede cargar la del sistema.
            }

            HotelTheme.apply();
            new MainView().setVisible(true);
        });
    }
}
