package com.eticaret.ui.common;

import com.eticaret.config.AppContext;
import com.eticaret.model.Customer;
import com.eticaret.model.User;
import com.eticaret.ui.Refreshable;
import com.eticaret.ui.UiUtil;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

/** Profil goruntuleme/guncelleme ve sifre degistirme. Kullanici yalnizca KENDI profilini gorur. */
public class ProfilePanel extends JPanel implements Refreshable {

    private final AppContext ctx;
    private final User user;
    private final JTextField username = new JTextField(24);
    private final JTextField fullName = new JTextField(24);
    private final JTextField email = new JTextField(24);
    private final JTextField phone = new JTextField(24);
    private final JTextArea address = new JTextArea(3, 24);

    public ProfilePanel(AppContext ctx, User user) {
        super(new GridLayout(1, 2, 12, 0));
        this.ctx = ctx;
        this.user = user;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        username.setEditable(false);
        address.setLineWrap(true);
        address.setWrapStyleWord(true);

        List<Object> fields = new ArrayList<>(List.of(
                "Kullanıcı adı:", username, "Rol:", new JLabel(user.getRole().getLabel()),
                "Ad Soyad:", fullName, "E-posta:", email, "Telefon:", phone));
        if (user instanceof Customer) {
            fields.add("Varsayılan adres:");
            fields.add(new JScrollPane(address));
        }
        JPanel profile = new JPanel(new BorderLayout());
        profile.setBorder(BorderFactory.createTitledBorder("Profil Bilgileri"));
        profile.add(UiUtil.form(fields.toArray()), BorderLayout.NORTH);
        JButton save = new JButton("Bilgilerimi Güncelle");
        save.addActionListener(e -> {
            if (UiUtil.run(this, () -> ctx.getAuthService().updateProfile(user, fullName.getText(),
                    email.getText(), phone.getText(), address.getText()))) {
                UiUtil.info(this, "Profiliniz güncellendi.");
                refresh();
            }
        });
        profile.add(wrapRight(save), BorderLayout.SOUTH);

        JPasswordField current = new JPasswordField(20);
        JPasswordField newPass = new JPasswordField(20);
        JPasswordField newPass2 = new JPasswordField(20);
        JPanel pwd = new JPanel(new BorderLayout());
        pwd.setBorder(BorderFactory.createTitledBorder("Şifre Değiştir"));
        pwd.add(UiUtil.form("Mevcut şifre:", current, "Yeni şifre:", newPass, "Yeni şifre (tekrar):", newPass2), BorderLayout.NORTH);
        JButton change = new JButton("Şifreyi Değiştir");
        change.addActionListener(e -> {
            if (UiUtil.run(this, () -> ctx.getAuthService().changePassword(user, new String(current.getPassword()),
                    new String(newPass.getPassword()), new String(newPass2.getPassword())))) {
                UiUtil.info(this, "Şifreniz değiştirildi.");
                current.setText("");
                newPass.setText("");
                newPass2.setText("");
            }
        });
        pwd.add(wrapRight(change), BorderLayout.SOUTH);

        add(profile);
        add(pwd);
        refresh();
    }

    private static JComponent wrapRight(JComponent c) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        p.add(c);
        return p;
    }

    @Override
    public void refresh() {
        username.setText(user.getUsername());
        fullName.setText(user.getFullName());
        email.setText(user.getEmail());
        phone.setText(user.getPhone() == null ? "" : user.getPhone());
        if (user instanceof Customer c) {
            address.setText(c.getAddress() == null ? "" : c.getAddress());
        }
    }
}
