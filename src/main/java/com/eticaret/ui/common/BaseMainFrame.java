package com.eticaret.ui.common;

import com.eticaret.config.AppConfig;
import com.eticaret.config.AppContext;
import com.eticaret.model.User;
import com.eticaret.pattern.observer.OrderObserver;
import com.eticaret.ui.LoginFrame;
import com.eticaret.ui.Refreshable;
import com.eticaret.ui.UiUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/**
 * Musteri ve yonetici ana pencerelerinin ortak iskeleti: ust bilgi cubugu, cikis butonu, sekmeler,
 * bildirim sayaci. Bu pencere de bir OBSERVER'dir: siparis olaylarinda acik sekmeyi ve
 * bildirim sayacini otomatik yeniler. Pencere kapaninca abonelikten cikar (bellek sizintisi olmasin).
 */
public abstract class BaseMainFrame extends JFrame {

    protected final AppContext ctx;
    protected final User user;
    protected final JTabbedPane tabs = new JTabbedPane();
    private NotificationsPanel notificationsPanel;
    private int notificationTabIndex = -1;

    private final OrderObserver uiRefresher = event -> SwingUtilities.invokeLater(this::refreshAfterOrderEvent);

    protected BaseMainFrame(AppContext ctx, User user) {
        super(AppConfig.APP_TITLE + " - " + user.getHomeScreenTitle());
        this.ctx = ctx;
        this.user = user;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 640));

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        header.add(UiUtil.title(user.getHomeScreenTitle()), BorderLayout.WEST);
        JPanel right = new JPanel();
        right.add(new JLabel("Hoş geldiniz, " + user.getDisplayName()));
        JButton logout = new JButton("Çıkış Yap");
        logout.addActionListener(e -> logout());
        right.add(logout);
        header.add(right, BorderLayout.EAST);

        tabs.addChangeListener(e -> refreshSelectedTab());

        JPanel root = new JPanel(new BorderLayout());
        root.add(header, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);

        ctx.getOrderEvents().subscribe(uiRefresher);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                ctx.getOrderEvents().unsubscribe(uiRefresher);
            }
        });
    }

    /** Alt siniflar kendi sekmelerini ekledikten sonra cagirir. */
    protected void addNotificationAndProfileTabs() {
        notificationsPanel = new NotificationsPanel(ctx, user, this::updateNotificationBadge);
        tabs.addTab("Bildirimler", notificationsPanel);
        notificationTabIndex = tabs.getTabCount() - 1;
        tabs.addTab("Profilim", new ProfilePanel(ctx, user));
        updateNotificationBadge();
        refreshSelectedTab();
        pack();
        setLocationRelativeTo(null);
    }

    protected void refreshSelectedTab() {
        Component c = tabs.getSelectedComponent();
        if (c instanceof Refreshable r) {
            r.refresh();
        }
    }

    private void refreshAfterOrderEvent() {
        refreshSelectedTab();
        updateNotificationBadge();
    }

    protected void updateNotificationBadge() {
        if (notificationTabIndex < 0) {
            return;
        }
        int unread = ctx.getNotificationService().countUnread(user);
        tabs.setTitleAt(notificationTabIndex, unread > 0 ? "Bildirimler (" + unread + ")" : "Bildirimler");
    }

    private void logout() {
        dispose();
        new LoginFrame(ctx).setVisible(true);
    }
}
