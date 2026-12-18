package com.mycompany.prolab3;

import com.mycompany.prolab3.ui.AnaPencere;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class PROLAB3 {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            AnaPencere pencere = new AnaPencere();
            pencere.setVisible(true);
        });
    }
}
