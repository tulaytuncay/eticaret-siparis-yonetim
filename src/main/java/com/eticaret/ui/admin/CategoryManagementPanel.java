package com.eticaret.ui.admin;

import com.eticaret.config.AppContext;
import com.eticaret.model.Category;
import com.eticaret.model.User;
import com.eticaret.ui.Refreshable;
import com.eticaret.ui.UiUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Kategori CRUD ekrani (yalnizca yonetici). */
public class CategoryManagementPanel extends JPanel implements Refreshable {

    private final AppContext ctx;
    private final User admin;
    private final DefaultTableModel model = UiUtil.readOnlyModel("ID", "Kategori Adı", "Açıklama");
    private final JTable table = UiUtil.table(model);
    private final JTextField name = new JTextField(20);
    private final JTextField description = new JTextField(20);
    private List<Category> categories = new ArrayList<>();
    private Integer editingId;

    public CategoryManagementPanel(AppContext ctx, User admin) {
        super(new BorderLayout());
        this.ctx = ctx;
        this.admin = admin;

        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row >= 0) {
                Category c = categories.get(row);
                editingId = c.getId();
                name.setText(c.getName());
                description.setText(c.getDescription());
            }
        });

        JPanel form = new JPanel(new BorderLayout());
        form.setBorder(BorderFactory.createTitledBorder("Kategori Bilgileri"));
        form.add(UiUtil.form("Ad *:", name, "Açıklama:", description), BorderLayout.NORTH);
        JButton newBtn = new JButton("Yeni");
        JButton save = new JButton("Kaydet");
        JButton delete = new JButton("Sil");
        newBtn.addActionListener(e -> clearForm());
        save.addActionListener(e -> save());
        delete.addActionListener(e -> delete());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(newBtn);
        buttons.add(delete);
        buttons.add(save);
        form.add(buttons, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(table), form);
        split.setResizeWeight(0.6);
        add(split, BorderLayout.CENTER);
    }

    private void clearForm() {
        editingId = null;
        table.clearSelection();
        name.setText("");
        description.setText("");
    }

    private void save() {
        boolean ok = UiUtil.run(this, () -> {
            if (editingId == null) {
                ctx.getCategoryService().create(admin, name.getText(), description.getText());
            } else {
                ctx.getCategoryService().update(admin, editingId, name.getText(), description.getText());
            }
        });
        if (ok) {
            UiUtil.info(this, "Kategori kaydedildi.");
            clearForm();
            refresh();
        }
    }

    private void delete() {
        if (editingId == null) {
            UiUtil.info(this, "Lütfen silinecek kategoriyi seçin.");
            return;
        }
        if (UiUtil.confirm(this, "'" + name.getText() + "' kategorisi silinsin mi?")
                && UiUtil.run(this, () -> ctx.getCategoryService().delete(admin, editingId))) {
            clearForm();
            refresh();
        }
    }

    @Override
    public void refresh() {
        UiUtil.run(this, () -> {
            categories = ctx.getCategoryService().listAll();
            model.setRowCount(0);
            for (Category c : categories) {
                model.addRow(new Object[]{c.getId(), c.getName(), c.getDescription()});
            }
        });
    }
}
