package com.eticaret.ui.common;

import com.eticaret.config.AppContext;
import com.eticaret.model.Notification;
import com.eticaret.model.User;
import com.eticaret.ui.Refreshable;
import com.eticaret.ui.UiUtil;
import com.eticaret.util.DateUtil;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** Observer'larin (CustomerNotificationObserver, LowStockAlertObserver) urettigi bildirimler burada gorunur. */
public class NotificationsPanel extends JPanel implements Refreshable {

    private final AppContext ctx;
    private final User user;
    private final Runnable onRead;
    private final DefaultTableModel model = UiUtil.readOnlyModel("Tarih", "Bildirim", "Durum");

    public NotificationsPanel(AppContext ctx, User user, Runnable onRead) {
        super(new BorderLayout(6, 6));
        this.ctx = ctx;
        this.user = user;
        this.onRead = onRead;
        var table = UiUtil.table(model);
        table.getColumnModel().getColumn(0).setMaxWidth(140);
        table.getColumnModel().getColumn(2).setMaxWidth(80);
        add(new JScrollPane(table), BorderLayout.CENTER);
        JButton markRead = new JButton("Tümünü Okundu İşaretle");
        markRead.addActionListener(e -> {
            ctx.getNotificationService().markAllRead(user);
            refresh();
            onRead.run();
        });
        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.add(markRead);
        add(south, BorderLayout.SOUTH);
    }

    @Override
    public void refresh() {
        UiUtil.run(this, () -> {
            model.setRowCount(0);
            for (Notification n : ctx.getNotificationService().listMine(user)) {
                model.addRow(new Object[]{DateUtil.display(n.getCreatedAt()), n.getMessage(), n.isRead() ? "Okundu" : "YENİ"});
            }
        });
    }
}
