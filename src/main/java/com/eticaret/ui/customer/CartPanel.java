package com.eticaret.ui.customer;

import com.eticaret.config.AppContext;
import com.eticaret.model.CartItem;
import com.eticaret.model.Customer;
import com.eticaret.ui.Refreshable;
import com.eticaret.ui.UiUtil;
import com.eticaret.util.MoneyUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

/** Sepet: adet guncelleme, cikarma, sistemin hesapladigi toplam ve siparisi tamamlama. */
public class CartPanel extends JPanel implements Refreshable {

    private final AppContext ctx;
    private final Customer customer;
    private final DefaultTableModel model = UiUtil.readOnlyModel("Ürün", "Birim Fiyat", "Adet", "Tutar", "Uyarı");
    private final JTable table = UiUtil.table(model);
    private final JLabel totalLabel = UiUtil.title("Toplam: ₺0,00");
    private final JSpinner qty = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
    private final JButton checkout = new JButton("Siparişi Tamamla");
    private List<CartItem> items = new ArrayList<>();

    public CartPanel(AppContext ctx, Customer customer) {
        super(new BorderLayout(6, 6));
        this.ctx = ctx;
        this.customer = customer;
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton updateQty = new JButton("Adedi Güncelle");
        JButton remove = new JButton("Sepetten Çıkar");
        updateQty.addActionListener(e -> withSelected(item -> {
            int q = (Integer) qty.getValue();
            if (UiUtil.run(this, () -> ctx.getCartService().updateQuantity(customer, item.getId(), q))) {
                refresh();
            }
        }));
        remove.addActionListener(e -> withSelected(item -> {
            if (UiUtil.run(this, () -> ctx.getCartService().removeItem(customer, item.getId()))) {
                refresh();
            }
        }));
        checkout.addActionListener(e -> {
            CheckoutDialog dialog = new CheckoutDialog(SwingUtilities.getWindowAncestor(this), ctx, customer);
            dialog.setVisible(true);
            refresh();
        });
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                qty.setValue(items.get(row).getQuantity());
            }
        });

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT));
        left.add(new JLabel("Adet:"));
        left.add(qty);
        left.add(updateQty);
        left.add(remove);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.add(totalLabel);
        right.add(checkout);
        JPanel south = new JPanel(new BorderLayout());
        south.add(left, BorderLayout.WEST);
        south.add(right, BorderLayout.EAST);
        add(south, BorderLayout.SOUTH);
    }

    private void withSelected(java.util.function.Consumer<CartItem> action) {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiUtil.info(this, "Lütfen sepetten bir ürün seçin.");
            return;
        }
        action.accept(items.get(row));
    }

    @Override
    public void refresh() {
        UiUtil.run(this, () -> {
            items = ctx.getCartService().getCart(customer);
            model.setRowCount(0);
            for (CartItem i : items) {
                String warning = !i.isProductActive() ? "Satıştan kaldırıldı"
                        : i.getQuantity() > i.getAvailableStock() ? "Stokta yalnızca " + i.getAvailableStock() + " adet var" : "";
                model.addRow(new Object[]{i.getProductName(), MoneyUtil.format(i.getUnitPrice()), i.getQuantity(),
                        MoneyUtil.format(i.getLineTotal()), warning});
            }
            totalLabel.setText("Toplam: " + MoneyUtil.format(ctx.getCartService().calculateTotal(items)));
            checkout.setEnabled(!items.isEmpty());
        });
    }
}
