package com.eticaret.ui.admin;

import com.eticaret.config.AppConfig;
import com.eticaret.config.AppContext;
import com.eticaret.model.Category;
import com.eticaret.model.Product;
import com.eticaret.model.User;
import com.eticaret.ui.Refreshable;
import com.eticaret.ui.UiUtil;
import com.eticaret.util.MoneyUtil;
import com.eticaret.util.Validator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/** Urun CRUD, arama, aktif/pasif ve stok guncelleme (yalnizca yonetici). */
public class ProductManagementPanel extends JPanel implements Refreshable {

    private static final Category ALL = new Category(0, "Tüm Kategoriler", null);

    private final AppContext ctx;
    private final User admin;
    private final JTextField searchName = new JTextField(14);
    private final JComboBox<Category> searchCategory = new JComboBox<>();
    private final DefaultTableModel model = UiUtil.readOnlyModel("ID", "Ürün", "Kategori", "Fiyat", "Stok", "Durum");
    private final JTable table = UiUtil.table(model);

    private final JTextField name = new JTextField(20);
    private final JTextArea description = new JTextArea(3, 20);
    private final JTextField price = new JTextField(10);
    private final JTextField stock = new JTextField(10);
    private final JComboBox<Category> category = new JComboBox<>();
    private final JCheckBox active = new JCheckBox("Satışta (aktif)", true);

    private List<Product> products = new ArrayList<>();
    private Integer editingId;

    public ProductManagementPanel(AppContext ctx, User admin) {
        super(new BorderLayout(6, 6));
        this.ctx = ctx;
        this.admin = admin;
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.add(new JLabel("Ürün adı:"));
        searchBar.add(searchName);
        searchBar.add(new JLabel("Kategori:"));
        searchBar.add(searchCategory);
        JButton search = new JButton("Ara");
        search.addActionListener(e -> loadProducts());
        searchName.addActionListener(e -> loadProducts());
        searchBar.add(search);
        searchBar.add(new JLabel("   (Kırmızı satırlar: stok < " + AppConfig.LOW_STOCK_THRESHOLD + ")"));
        add(searchBar, BorderLayout.NORTH);

        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.setDefaultRenderer(Object.class, new LowStockRenderer());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                fillForm(products.get(table.getSelectedRow()));
            }
        });

        description.setLineWrap(true);
        description.setWrapStyleWord(true);
        JPanel form = new JPanel(new BorderLayout());
        form.setBorder(BorderFactory.createTitledBorder("Ürün Bilgileri"));
        form.add(UiUtil.form("Ad *:", name, "Açıklama:", new JScrollPane(description), "Fiyat (₺) *:", price,
                "Stok *:", stock, "Kategori *:", category, "", active), BorderLayout.NORTH);

        JButton newBtn = new JButton("Yeni Ürün");
        JButton save = new JButton("Kaydet");
        JButton delete = new JButton("Sil");
        JButton toggle = new JButton("Aktif / Pasif Yap");
        JButton stockBtn = new JButton("Stok Güncelle");
        newBtn.addActionListener(e -> clearForm());
        save.addActionListener(e -> save());
        delete.addActionListener(e -> delete());
        toggle.addActionListener(e -> toggleActive());
        stockBtn.addActionListener(e -> updateStock());
        JPanel buttons = new JPanel(new GridLayout(0, 3, 4, 4));
        buttons.add(newBtn);
        buttons.add(save);
        buttons.add(delete);
        buttons.add(toggle);
        buttons.add(stockBtn);
        form.add(buttons, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(table), form);
        split.setResizeWeight(0.62);
        add(split, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        UiUtil.run(this, () -> {
            List<Category> cats = ctx.getCategoryService().listAll();
            searchCategory.removeAllItems();
            searchCategory.addItem(ALL);
            category.removeAllItems();
            for (Category c : cats) {
                searchCategory.addItem(c);
                category.addItem(c);
            }
        });
        loadProducts();
    }

    private void loadProducts() {
        UiUtil.run(this, () -> {
            Category c = (Category) searchCategory.getSelectedItem();
            Integer catId = (c == null || c.getId() == 0) ? null : c.getId();
            products = ctx.getProductService().searchForAdmin(admin, searchName.getText(), catId);
            model.setRowCount(0);
            for (Product p : products) {
                model.addRow(new Object[]{p.getId(), p.getName(), p.getCategoryName(), MoneyUtil.format(p.getPrice()),
                        p.getStock(), p.isActive() ? "Aktif" : "Pasif"});
            }
        });
    }

    private void fillForm(Product p) {
        editingId = p.getId();
        name.setText(p.getName());
        description.setText(p.getDescription());
        price.setText(p.getPrice().toPlainString());
        stock.setText(String.valueOf(p.getStock()));
        active.setSelected(p.isActive());
        for (int i = 0; i < category.getItemCount(); i++) {
            if (category.getItemAt(i).getId() == p.getCategoryId()) {
                category.setSelectedIndex(i);
            }
        }
    }

    private void clearForm() {
        editingId = null;
        table.clearSelection();
        name.setText("");
        description.setText("");
        price.setText("");
        stock.setText("");
        active.setSelected(true);
    }

    private void save() {
        boolean ok = UiUtil.run(this, () -> {
            Category c = (Category) category.getSelectedItem();
            Integer catId = c == null ? null : c.getId();
            var p = Validator.parsePositiveMoney(price.getText(), "Fiyat");
            int s = Validator.parseNonNegativeInt(stock.getText(), "Stok");
            if (editingId == null) {
                ctx.getProductService().create(admin, name.getText(), description.getText(), p, s, catId, active.isSelected());
            } else {
                ctx.getProductService().update(admin, editingId, name.getText(), description.getText(), p, s, catId, active.isSelected());
            }
        });
        if (ok) {
            UiUtil.info(this, "Ürün kaydedildi.");
            clearForm();
            loadProducts();
        }
    }

    private void delete() {
        if (editingId == null) {
            UiUtil.info(this, "Lütfen silinecek ürünü seçin.");
            return;
        }
        if (UiUtil.confirm(this, "'" + name.getText() + "' silinsin mi?")
                && UiUtil.run(this, () -> ctx.getProductService().delete(admin, editingId))) {
            clearForm();
            loadProducts();
        }
    }

    private void toggleActive() {
        if (editingId == null) {
            UiUtil.info(this, "Lütfen bir ürün seçin.");
            return;
        }
        boolean newState = !active.isSelected();
        if (UiUtil.run(this, () -> ctx.getProductService().setActive(admin, editingId, newState))) {
            UiUtil.info(this, "Ürün " + (newState ? "aktif" : "pasif") + " yapıldı.");
            active.setSelected(newState);
            loadProducts();
        }
    }

    private void updateStock() {
        if (editingId == null) {
            UiUtil.info(this, "Lütfen bir ürün seçin.");
            return;
        }
        String input = JOptionPane.showInputDialog(this, "Yeni stok miktarı:", stock.getText());
        if (input == null) {
            return;
        }
        int id = editingId;
        if (UiUtil.run(this, () -> ctx.getProductService().updateStock(admin, id,
                Validator.parseNonNegativeInt(input, "Stok")))) {
            stock.setText(input.trim());
            loadProducts();
        }
    }

    /** Stogu kritik seviyenin altindaki urunleri kirmizi gosterir. */
    private class LowStockRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object value, boolean selected, boolean focus, int row, int col) {
            Component c = super.getTableCellRendererComponent(t, value, selected, focus, row, col);
            if (!selected) {
                boolean low = row < products.size() && products.get(row).getStock() < AppConfig.LOW_STOCK_THRESHOLD;
                c.setForeground(low ? new Color(180, 0, 0) : t.getForeground());
            }
            return c;
        }
    }
}
