package com.eticaret.ui;

import com.eticaret.config.AppContext;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/** Musteri kayit ekrani (Create). */
public class RegisterDialog extends JDialog {

    public RegisterDialog(JFrame owner, AppContext ctx) {
        super(owner, "Yeni Müşteri Kaydı", true);
        JTextField username = new JTextField(22);
        JTextField email = new JTextField(22);
        JPasswordField password = new JPasswordField(22);
        JPasswordField password2 = new JPasswordField(22);
        JTextField fullName = new JTextField(22);
        JTextField phone = new JTextField(22);
        JTextArea address = new JTextArea(3, 22);
        address.setLineWrap(true);
        address.setWrapStyleWord(true);

        JPanel form = UiUtil.form(
                "Kullanıcı adı *:", username,
                "E-posta *:", email,
                "Şifre * (en az 6):", password,
                "Şifre (tekrar) *:", password2,
                "Ad Soyad *:", fullName,
                "Telefon (05XX...):", phone,
                "Adres:", new JScrollPane(address));

        JButton save = new JButton("Kaydol");
        JButton cancel = new JButton("Vazgeç");
        save.addActionListener(e -> {
            boolean ok = UiUtil.run(this, () -> ctx.getAuthService().registerCustomer(
                    username.getText(), email.getText(),
                    new String(password.getPassword()), new String(password2.getPassword()),
                    fullName.getText(), phone.getText(), address.getText()));
            if (ok) {
                UiUtil.info(this, "Kaydınız oluşturuldu. Şimdi giriş yapabilirsiniz.");
                dispose();
            }
        });
        cancel.addActionListener(e -> dispose());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(save);

        JPanel root = new JPanel(new BorderLayout());
        root.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        root.add(form, BorderLayout.CENTER);
        root.add(buttons, BorderLayout.SOUTH);
        setContentPane(root);
        pack();
        setLocationRelativeTo(owner);
    }
}
