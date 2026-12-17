package com.eticaret.ui.customer;

import com.eticaret.config.AppContext;
import com.eticaret.model.Customer;
import com.eticaret.model.Order;
import com.eticaret.pattern.state.OrderAction;
import com.eticaret.ui.Refreshable;
import com.eticaret.ui.UiUtil;
import com.eticaret.ui.common.OrderDetailDialog;
import com.eticaret.util.DateUtil;
import com.eticaret.util.MoneyUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Musterinin yalnizca KENDI siparisleri: listeleme, detay, durum takibi, uygun durumdaysa iptal. */
public class MyOrdersPanel extends JPanel implements Refreshable {

    private final AppContext ctx;
    private final Customer customer;
    private final DefaultTableModel model = UiUtil.readOnlyModel("Sipariş No", "Tarih", "Tutar", "Ödeme", "Ödeme Durumu", "Sipariş Durumu");
    private final JTable table = UiUtil.table(model);
    private final JButton cancel = new JButton("Siparişi İptal Et");
    private List<Order> orders = new ArrayList<>();

    public MyOrdersPanel(AppContext ctx, Customer customer) {
        super(new BorderLayout(6, 6));
        this.ctx = ctx;
        this.customer = customer;
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton detail = new JButton("Detay / Durum Takibi");
        detail.addActionListener(e -> openDetail());
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openDetail();
                }
            }
        });
        table.getSelectionModel().addListSelectionListener(e -> updateButtons());
        cancel.addActionListener(e -> cancelSelected());

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(cancel);
        south.add(detail);
        add(south, BorderLayout.SOUTH);
    }

    private Order selected() {
        int row = table.getSelectedRow();
        return row < 0 ? null : orders.get(row);
    }

    private void updateButtons() {
        Order o = selected();
        // Butonun aktifligine de State karar verir
        cancel.setEnabled(o != null && o.isCancellableByCustomer());
    }

    private void openDetail() {
        Order o = selected();
        if (o == null) {
            UiUtil.info(this, "Lütfen bir sipariş seçin.");
            return;
        }
        new OrderDetailDialog(SwingUtilities.getWindowAncestor(this), ctx, customer, o.getId(), this::refresh).setVisible(true);
    }

    private void cancelSelected() {
        Order o = selected();
        if (o == null || !UiUtil.confirm(this, "#" + o.getId() + " numaralı sipariş iptal edilsin mi?")) {
            return;
        }
        if (UiUtil.run(this, () -> ctx.getOrderService().performAction(customer, o.getId(), OrderAction.CANCEL))) {
            UiUtil.info(this, "Siparişiniz iptal edildi.");
            refresh();
        }
    }

    @Override
    public void refresh() {
        UiUtil.run(this, () -> {
            orders = ctx.getOrderService().listMyOrders(customer);
            model.setRowCount(0);
            for (Order o : orders) {
                model.addRow(new Object[]{"#" + o.getId(), DateUtil.display(o.getOrderDate()), MoneyUtil.format(o.getTotalAmount()),
                        o.getPaymentMethod(), o.getPaymentStatus(), o.getStatus().getLabel()});
            }
            updateButtons();
        });
    }
}
