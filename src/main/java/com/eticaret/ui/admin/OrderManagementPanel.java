package com.eticaret.ui.admin;

import com.eticaret.config.AppContext;
import com.eticaret.model.Order;
import com.eticaret.model.OrderStatus;
import com.eticaret.model.User;
import com.eticaret.service.OrderFilter;
import com.eticaret.ui.Refreshable;
import com.eticaret.ui.UiUtil;
import com.eticaret.ui.common.OrderDetailDialog;
import com.eticaret.util.DateUtil;
import com.eticaret.util.MoneyUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/** Tum siparisler: musteri / tarih araligi / durum filtresi ve durum guncelleme. */
public class OrderManagementPanel extends JPanel implements Refreshable {

    private final AppContext ctx;
    private final User admin;
    private final JTextField customer = new JTextField(12);
    private final JTextField from = new JTextField(9);
    private final JTextField to = new JTextField(9);
    private final JComboBox<Object> status = new JComboBox<>();
    private final DefaultTableModel model = UiUtil.readOnlyModel("No", "Müşteri", "Tarih", "Tutar", "Ödeme Yöntemi", "Ödeme Durumu", "Durum");
    private final JTable table = UiUtil.table(model);
    private List<Order> orders = new ArrayList<>();

    public OrderManagementPanel(AppContext ctx, User admin) {
        super(new BorderLayout(6, 6));
        this.ctx = ctx;
        this.admin = admin;
        setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));

        status.addItem("Tüm Durumlar");
        for (OrderStatus s : OrderStatus.values()) {
            status.addItem(s);
        }

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filters.add(new JLabel("Müşteri:"));
        filters.add(customer);
        filters.add(new JLabel("Tarih (yyyy-aa-gg):"));
        filters.add(from);
        filters.add(new JLabel("-"));
        filters.add(to);
        filters.add(new JLabel("Durum:"));
        filters.add(status);
        JButton filter = new JButton("Filtrele");
        JButton clear = new JButton("Temizle");
        filter.addActionListener(e -> refresh());
        clear.addActionListener(e -> {
            customer.setText("");
            from.setText("");
            to.setText("");
            status.setSelectedIndex(0);
            refresh();
        });
        filters.add(filter);
        filters.add(clear);
        add(filters, BorderLayout.NORTH);

        table.getColumnModel().getColumn(0).setMaxWidth(60);
        add(new JScrollPane(table), BorderLayout.CENTER);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openDetail();
                }
            }
        });

        JButton detail = new JButton("Detay / Durum Güncelle");
        detail.addActionListener(e -> openDetail());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(new JLabel("Durum değiştirmek için siparişi açın (çift tıklama)."));
        south.add(detail);
        add(south, BorderLayout.SOUTH);
    }

    private void openDetail() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiUtil.info(this, "Lütfen bir sipariş seçin.");
            return;
        }
        new OrderDetailDialog(SwingUtilities.getWindowAncestor(this), ctx, admin, orders.get(row).getId(), this::refresh)
                .setVisible(true);
    }

    @Override
    public void refresh() {
        UiUtil.run(this, () -> {
            Object s = status.getSelectedItem();
            OrderFilter filter = new OrderFilter(customer.getText(),
                    DateUtil.parseUserDate(from.getText(), "Başlangıç tarihi"),
                    DateUtil.parseUserDate(to.getText(), "Bitiş tarihi"),
                    s instanceof OrderStatus os ? os : null);
            orders = ctx.getOrderService().listAll(admin, filter);
            model.setRowCount(0);
            for (Order o : orders) {
                model.addRow(new Object[]{o.getId(), o.getCustomerName(), DateUtil.display(o.getOrderDate()),
                        MoneyUtil.format(o.getTotalAmount()), o.getPaymentMethod(), o.getPaymentStatus(), o.getStatus().getLabel()});
            }
        });
    }
}
