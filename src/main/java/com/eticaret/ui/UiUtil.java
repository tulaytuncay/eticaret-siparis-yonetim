package com.eticaret.ui;

import com.eticaret.exception.AuthorizationException;
import com.eticaret.exception.BusinessException;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Arayuz yardimcilari: hata/bilgi mesajlari, salt okunur tablolar, form duzeni. */
public final class UiUtil {

    private UiUtil() {
    }

    /**
     * Verilen islemi calistirir; hata olursa turune gore uygun mesaji gosterir.
     * Boylece her butonda ayri try-catch yazmak gerekmez.
     * @return islem basariliysa true
     */
    public static boolean run(Component parent, Runnable action) {
        try {
            action.run();
            return true;
        } catch (AuthorizationException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Yetkisiz İşlem", JOptionPane.ERROR_MESSAGE);
        } catch (BusinessException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Uyarı", JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(parent, "Beklenmeyen bir hata oluştu:\n" + e.getMessage(),
                    "Hata", JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Bilgi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Onay", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Hucreleri dogrudan duzenlenemeyen tablo modeli. */
    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setRowHeight(24);
        table.getTableHeader().setReorderingAllowed(false);
        table.setFillsViewportHeight(true);
        return table;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 16f));
        return label;
    }

    /** "Etiket: alan" satirlarindan olusan form paneli olusturur. */
    public static JPanel form(Object... labelAndFieldPairs) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labelAndFieldPairs.length; i += 2) {
            int row = i / 2;
            gc.gridx = 0;
            gc.gridy = row;
            gc.weightx = 0;
            gc.fill = GridBagConstraints.NONE;
            panel.add(new JLabel(String.valueOf(labelAndFieldPairs[i])), gc);
            gc.gridx = 1;
            gc.weightx = 1;
            gc.fill = GridBagConstraints.HORIZONTAL;
            panel.add((JComponent) labelAndFieldPairs[i + 1], gc);
        }
        return panel;
    }
}
