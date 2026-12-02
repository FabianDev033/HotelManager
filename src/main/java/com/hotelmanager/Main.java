package com.hotelmanager;

import com.hotelmanager.view.MainView;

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

            new MainView().setVisible(true);
        });
    }
}
