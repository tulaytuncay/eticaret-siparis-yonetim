package com.eticaret.ui;

import com.eticaret.config.AppConfig;
import com.eticaret.config.AppContext;
import com.eticaret.model.Customer;
import com.eticaret.model.User;
import com.eticaret.ui.admin.AdminFrame;
import com.eticaret.ui.customer.CustomerFrame;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** Giris ekrani. Giris yapan kullanicinin ROLUNE gore farkli ana pencere acilir. */
public class LoginFrame extends JFrame {

    private final AppContext ctx;
    private final JTextField loginField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);

    public LoginFrame(AppContext ctx) {
        super(AppConfig.APP_TITLE + " - Giriş");
        this.ctx = ctx;
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        root.add(UiUtil.title("Hoş geldiniz"), BorderLayout.NORTH);
        root.add(UiUtil.form("Kullanıcı adı / e-posta:", loginField, "Şifre:", passwordField), BorderLayout.CENTER);

        JButton loginBtn = new JButton("Giriş Yap");
        JButton registerBtn = new JButton("Kayıt Ol");
        loginBtn.addActionListener(e -> doLogin());
        registerBtn.addActionListener(e -> new RegisterDialog(this, ctx).setVisible(true));
        passwordField.addActionListener(e -> doLogin());

        JPanel south = new JPanel(new BorderLayout());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(registerBtn);
        buttons.add(loginBtn);
        south.add(buttons, BorderLayout.NORTH);
        JLabel hint = new JLabel("<html><small>Demo hesaplar → Yönetici: <b>admin / admin123</b> &nbsp; "
                + "Müşteri: <b>musteri / musteri123</b></small></html>");
        south.add(hint, BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(loginBtn);
        pack();
        setLocationRelativeTo(null);
    }

    private void doLogin() {
        UiUtil.run(this, () -> {
            User user = ctx.getAuthService().login(loginField.getText(), new String(passwordField.getPassword()));
            openHomeScreen(user);
            dispose();
        });
    }

    /** Rol bazli yonlendirme: yonetici yonetim paneline, musteri magaza ekranina gider. */
    private void openHomeScreen(User user) {
        JFrame home = user.canManageStore()
                ? new AdminFrame(ctx, user)
                : new CustomerFrame(ctx, (Customer) user);
        home.setVisible(true);
    }
}
