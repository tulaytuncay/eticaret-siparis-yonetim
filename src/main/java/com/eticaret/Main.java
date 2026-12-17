package com.eticaret;

import com.eticaret.config.AppContext;
import com.eticaret.ui.LoginFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Uygulamanin giris noktasi. */
public class Main {

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                }
            }
        } catch (Exception ignored) {
            // Varsayilan gorunumle devam et
        }

        SwingUtilities.invokeLater(() -> {
            try {
                AppContext ctx = new AppContext();
                new LoginFrame(ctx).setVisible(true);
            } catch (RuntimeException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(null,
                        "Uygulama başlatılamadı:\n" + e.getMessage()
                                + "\n\nSQLite sürücüsünün yüklü olduğundan emin olun (README > Kurulum).",
                        "Başlatma Hatası", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
