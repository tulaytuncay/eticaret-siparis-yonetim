package com.eticaret.ui.customer;

import com.eticaret.config.AppContext;
import com.eticaret.model.Customer;
import com.eticaret.pattern.facade.CheckoutFacade;
import com.eticaret.pattern.strategy.BankTransferPayment;
import com.eticaret.pattern.strategy.CashOnDeliveryPayment;
import com.eticaret.pattern.strategy.CreditCardPayment;
import com.eticaret.pattern.strategy.PaymentStrategy;
import com.eticaret.ui.UiUtil;
import com.eticaret.util.MoneyUtil;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.math.BigDecimal;

/**
 * Odeme ekrani. Kullanici odeme yontemini sectikce farkli bir PaymentStrategy nesnesi olusur
 * ve ucret/indirim aninda yeniden hesaplanir. Siparis, tek satirla Facade uzerinden verilir.
 */
public class CheckoutDialog extends JDialog {

    private final AppContext ctx;
    private final Customer customer;
    private final JTextArea address = new JTextArea(3, 30);
    private final JRadioButton card = new JRadioButton("Kredi Kartı", true);
    private final JRadioButton cash = new JRadioButton("Kapıda Ödeme (+" + MoneyUtil.format(com.eticaret.config.AppConfig.CASH_ON_DELIVERY_FEE) + ")");
    private final JRadioButton transfer = new JRadioButton("Havale / EFT (%2 indirim)");
    private final JTextField cardHolder = new JTextField(20);
    private final JTextField cardNumber = new JTextField("4111 1111 1111 1111", 20);
    private final JTextField expiry = new JTextField("12/29", 6);
    private final JTextField cvv = new JTextField("123", 4);
    private final JLabel summary = new JLabel();
    private JPanel cardPanel;

    public CheckoutDialog(Window owner, AppContext ctx, Customer customer) {
        super(owner, "Siparişi Tamamla", ModalityType.APPLICATION_MODAL);
        this.ctx = ctx;
        this.customer = customer;

        address.setLineWrap(true);
        address.setWrapStyleWord(true);
        address.setText(customer.getAddress() == null ? "" : customer.getAddress());
        cardHolder.setText(customer.getFullName());

        ButtonGroup group = new ButtonGroup();
        group.add(card);
        group.add(cash);
        group.add(transfer);
        card.addActionListener(e -> onPaymentChanged());
        cash.addActionListener(e -> onPaymentChanged());
        transfer.addActionListener(e -> onPaymentChanged());

        JPanel addressPanel = new JPanel(new BorderLayout());
        addressPanel.setBorder(BorderFactory.createTitledBorder("Teslimat Adresi"));
        addressPanel.add(new JScrollPane(address));

        JPanel methods = new JPanel();
        methods.setLayout(new BoxLayout(methods, BoxLayout.Y_AXIS));
        methods.add(card);
        methods.add(cash);
        methods.add(transfer);
        cardPanel = UiUtil.form("Kart üzerindeki isim:", cardHolder, "Kart numarası:", cardNumber,
                "Son kullanma (AA/YY):", expiry, "CVV:", cvv);
        JPanel paymentPanel = new JPanel(new BorderLayout());
        paymentPanel.setBorder(BorderFactory.createTitledBorder("Ödeme Yöntemi (simülasyon)"));
        paymentPanel.add(methods, BorderLayout.NORTH);
        paymentPanel.add(cardPanel, BorderLayout.CENTER);

        JPanel center = new JPanel();
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.add(addressPanel);
        center.add(paymentPanel);

        JButton confirm = new JButton("Siparişi Onayla");
        JButton cancel = new JButton("Vazgeç");
        confirm.addActionListener(e -> placeOrder());
        cancel.addActionListener(e -> dispose());
        JPanel south = new JPanel(new BorderLayout());
        south.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        south.add(summary, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttons.add(cancel);
        buttons.add(confirm);
        south.add(buttons, BorderLayout.SOUTH);

        JPanel root = new JPanel(new BorderLayout());
        root.add(center, BorderLayout.CENTER);
        root.add(south, BorderLayout.SOUTH);
        setContentPane(root);
        onPaymentChanged();
        pack();
        setLocationRelativeTo(owner);
    }

    /** Kullanicinin secimine gore uygun STRATEJI nesnesi. */
    private PaymentStrategy selectedStrategy() {
        if (cash.isSelected()) {
            return new CashOnDeliveryPayment();
        }
        if (transfer.isSelected()) {
            return new BankTransferPayment();
        }
        return new CreditCardPayment(cardHolder.getText(), cardNumber.getText(), expiry.getText(), cvv.getText());
    }

    private void onPaymentChanged() {
        for (var c : cardPanel.getComponents()) {
            c.setEnabled(card.isSelected());
        }
        UiUtil.run(this, () -> {
            BigDecimal[] t = ctx.getCheckoutFacade().previewTotals(customer, selectedStrategy());
            summary.setText("<html>Ara toplam: " + MoneyUtil.format(t[0])
                    + " &nbsp;&nbsp; Ödeme ücreti/indirimi: " + MoneyUtil.format(t[1])
                    + " &nbsp;&nbsp; <b>Ödenecek: " + MoneyUtil.format(t[2]) + "</b></html>");
        });
    }

    private void placeOrder() {
        UiUtil.run(this, () -> {
            CheckoutFacade.CheckoutResult result =
                    ctx.getCheckoutFacade().placeOrder(customer, address.getText(), selectedStrategy());
            UiUtil.info(this, "Siparişiniz alındı! Sipariş no: #" + result.order().getId()
                    + "\nToplam: " + MoneyUtil.format(result.order().getTotalAmount())
                    + "\n" + result.paymentMessage());
            dispose();
        });
    }
}
