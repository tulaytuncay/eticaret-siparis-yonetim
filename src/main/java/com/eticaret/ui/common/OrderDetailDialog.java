package com.eticaret.ui.common;

import com.eticaret.config.AppContext;
import com.eticaret.model.Order;
import com.eticaret.model.OrderItem;
import com.eticaret.model.OrderStatusHistory;
import com.eticaret.model.User;
import com.eticaret.pattern.state.OrderAction;
import com.eticaret.ui.UiUtil;
import com.eticaret.util.DateUtil;
import com.eticaret.util.MoneyUtil;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Window;

/**
 * Siparis detayi + durum gecmisi. Hem musteri hem yonetici kullanir.
 * Butonlar, siparisin MEVCUT DURUM NESNESININ getAvailableActions() sonucuna gore olusturulur (State).
 * Musteri icin yalnizca "Iptal Et" butonu ve yalnizca durum izin veriyorsa gosterilir.
 */
public class OrderDetailDialog extends JDialog {

    private final AppContext ctx;
    private final User user;
    private final int orderId;
    private final Runnable onChange;

    private final JPanel infoPanel = new JPanel();
    private final DefaultTableModel itemsModel = UiUtil.readOnlyModel("Ürün", "Birim Fiyat", "Adet", "Tutar");
    private final DefaultTableModel historyModel = UiUtil.readOnlyModel("Tarih", "Eski Durum", "Yeni Durum", "İşlemi Yapan");
    private final JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));

    public OrderDetailDialog(Window owner, AppContext ctx, User user, int orderId, Runnable onChange) {
        super(owner, "Sipariş #" + orderId, ModalityType.APPLICATION_MODAL);
        this.ctx = ctx;
        this.user = user;
        this.orderId = orderId;
        this.onChange = onChange;

        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Ürünler", new JScrollPane(UiUtil.table(itemsModel)));
        tabs.addTab("Durum Geçmişi", new JScrollPane(UiUtil.table(historyModel)));

        JPanel root = new JPanel(new BorderLayout(6, 6));
        root.add(infoPanel, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        root.add(actionPanel, BorderLayout.SOUTH);
        setContentPane(root);
        setPreferredSize(new Dimension(720, 520));

        reload();
        pack();
        setLocationRelativeTo(owner);
    }

    private void reload() {
        UiUtil.run(this, () -> {
            Order order = ctx.getOrderService().getDetail(user, orderId);

            infoPanel.removeAll();
            infoPanel.add(UiUtil.title("Sipariş #" + order.getId() + " — " + order.getStatus().getLabel()));
            infoPanel.add(new JLabel("Müşteri: " + order.getCustomerName() + "    Tarih: " + DateUtil.display(order.getOrderDate())));
            infoPanel.add(new JLabel("Teslimat adresi: " + order.getShippingAddress()));
            infoPanel.add(new JLabel("Ödeme: " + order.getPaymentMethod() + " (" + order.getPaymentStatus() + ")"));
            infoPanel.add(new JLabel("Ara toplam: " + MoneyUtil.format(order.getSubtotal())
                    + "   Ödeme ücreti/indirimi: " + MoneyUtil.format(order.getPaymentFee())
                    + "   GENEL TOPLAM: " + MoneyUtil.format(order.getTotalAmount())));

            itemsModel.setRowCount(0);
            for (OrderItem i : order.getItems()) {
                itemsModel.addRow(new Object[]{i.getProductName(), MoneyUtil.format(i.getUnitPrice()),
                        i.getQuantity(), MoneyUtil.format(i.getLineTotal())});
            }

            historyModel.setRowCount(0);
            for (OrderStatusHistory h : ctx.getOrderService().getHistory(user, orderId)) {
                historyModel.addRow(new Object[]{DateUtil.display(h.getChangedAt()),
                        h.getOldStatus() == null ? "-" : h.getOldStatus().getLabel(),
                        h.getNewStatus().getLabel(), h.getChangedBy()});
            }

            buildActionButtons(order);
            infoPanel.revalidate();
            infoPanel.repaint();
        });
    }

    private void buildActionButtons(Order order) {
        actionPanel.removeAll();
        if (user.canManageStore()) {
            // Yonetici: mevcut durumun izin verdigi tum gecisler
            for (OrderAction action : order.getAvailableActions()) {
                actionPanel.add(actionButton(action));
            }
        } else if (order.isCancellableByCustomer()) {
            actionPanel.add(actionButton(OrderAction.CANCEL));
        }
        if (order.getAvailableActions().isEmpty()) {
            actionPanel.add(new JLabel("Bu sipariş son durumunda; başka bir duruma geçirilemez."));
        }
        JButton close = new JButton("Kapat");
        close.addActionListener(e -> dispose());
        actionPanel.add(close);
        actionPanel.revalidate();
        actionPanel.repaint();
    }

    private JButton actionButton(OrderAction action) {
        JButton b = new JButton(action.getLabel());
        b.addActionListener(e -> {
            if (action == OrderAction.CANCEL && !UiUtil.confirm(this, "Sipariş iptal edilecek ve stoklar geri yüklenecek. Emin misiniz?")) {
                return;
            }
            if (UiUtil.run(this, () -> ctx.getOrderService().performAction(user, orderId, action))) {
                reload();
                if (onChange != null) {
                    onChange.run();
                }
            }
        });
        return b;
    }
}
