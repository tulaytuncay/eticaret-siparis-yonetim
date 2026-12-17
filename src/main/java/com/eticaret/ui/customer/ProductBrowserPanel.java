package com.eticaret.ui.customer;

import com.eticaret.config.AppContext;
import com.eticaret.model.Category;
import com.eticaret.model.Customer;
import com.eticaret.model.Product;
import com.eticaret.ui.Refreshable;
import com.eticaret.ui.UiUtil;
import com.eticaret.util.MoneyUtil;
import com.eticaret.util.Validator;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Urun arama (ad, kategori, fiyat araligi), urun detayi ve sepete ekleme. */
public class ProductBrowserPanel extends JPanel implements Refreshable {

    private static final Category ALL = new Category(0, "Tüm Kategoriler", null);

    private final AppContext ctx;
    private final Customer customer;
    private final JTextField nameField = new JTextField(14);
    private final JComboBox<Category> categoryBox = new JComboBox<>();
    private final JTextField minPrice = new JTextField(6);
    private final JTextField maxPrice = new JTextField(6);
    private final DefaultTableModel model = UiUtil.readOnlyModel("Ürün", "Kategori", "Fiyat", "Stok Durumu");
    private final JTable table = UiUtil.table(model);
    private final JTextArea detail = new JTextArea(8, 30);
    private final JSpinner qty = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JButton addToCart = new JButton("Sepete Ekle");
    private List<Product> products = new ArrayList<>();

    public ProductBrowserPanel(AppContext ctx, Customer customer) {
        super(new BorderLayout(6, 6));
        this.ctx = ctx;
        this.customer = customer;
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Ürün adı:"));
        filters.add(nameField);
        filters.add(new JLabel("Kategori:"));
        filters.add(categoryBox);
        filters.add(new JLabel("Fiyat (₺):"));
        filters.add(minPrice);
        filters.add(new JLabel("-"));
        filters.add(maxPrice);
        JButton search = new JButton("Ara");
        JButton clear = new JButton("Temizle");
        search.addActionListener(e -> search());
        nameField.addActionListener(e -> search());
        clear.addActionListener(e -> {
            nameField.setText("");
            minPrice.setText("");
            maxPrice.setText("");
            categoryBox.setSelectedIndex(0);
            search();
        });
        filters.add(search);
        filters.add(clear);
        add(filters, BorderLayout.NORTH);

        detail.setEditable(false);
        detail.setLineWrap(true);
        detail.setWrapStyleWord(true);
        JPanel detailPanel = new JPanel(new BorderLayout(4, 4));
        detailPanel.setBorder(BorderFactory.createTitledBorder("Ürün Detayı"));
        detailPanel.add(new JScrollPane(detail), BorderLayout.CENTER);
        JPanel buy = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buy.add(new JLabel("Adet:"));
        buy.add(qty);
        buy.add(addToCart);
        detailPanel.add(buy, BorderLayout.SOUTH);
        addToCart.setEnabled(false);
        addToCart.addActionListener(e -> addSelectedToCart());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showDetail();
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, new JScrollPane(table), detailPanel);
        split.setResizeWeight(0.62);
        add(split, BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        Object selected = categoryBox.getSelectedItem();
        categoryBox.removeAllItems();
        categoryBox.addItem(ALL);
        UiUtil.run(this, () -> ctx.getCategoryService().listAll().forEach(categoryBox::addItem));
        if (selected != null) {
            for (int i = 0; i < categoryBox.getItemCount(); i++) {
                if (categoryBox.getItemAt(i).getId() == ((Category) selected).getId()) {
                    categoryBox.setSelectedIndex(i);
                }
            }
        }
        search();
    }

    private void search() {
        UiUtil.run(this, () -> {
            Category c = (Category) categoryBox.getSelectedItem();
            Integer categoryId = (c == null || c.getId() == 0) ? null : c.getId();
            BigDecimal min = Validator.parseMoney(minPrice.getText(), "En düşük fiyat");
            BigDecimal max = Validator.parseMoney(maxPrice.getText(), "En yüksek fiyat");
            products = ctx.getProductService().searchForCustomer(nameField.getText(), categoryId, min, max);
            model.setRowCount(0);
            for (Product p : products) {
                model.addRow(new Object[]{p.getName(), p.getCategoryName(), MoneyUtil.format(p.getPrice()), p.getStockStatusText()});
            }
            detail.setText(products.isEmpty() ? "Aramanıza uygun ürün bulunamadı." : "Detay görmek için bir ürün seçin.");
            addToCart.setEnabled(false);
        });
    }

    private Product selected() {
        int row = table.getSelectedRow();
        return row < 0 ? null : products.get(row);
    }

    private void showDetail() {
        Product p = selected();
        if (p == null) {
            addToCart.setEnabled(false);
            return;
        }
        detail.setText(p.getName() + "\n\n"
                + "Kategori: " + p.getCategoryName() + "\n"
                + "Fiyat: " + MoneyUtil.format(p.getPrice()) + "\n"
                + "Stok: " + p.getStockStatusText() + "\n\n"
                + "Açıklama:\n" + (p.getDescription() == null ? "-" : p.getDescription()));
        addToCart.setEnabled(p.isInStock());
    }

    private void addSelectedToCart() {
        Product p = selected();
        if (p == null) {
            return;
        }
        int q = (Integer) qty.getValue();
        if (UiUtil.run(this, () -> ctx.getCartService().addToCart(customer, p.getId(), q))) {
            UiUtil.info(this, q + " adet '" + p.getName() + "' sepetinize eklendi.");
            qty.setValue(1);
        }
    }
}
