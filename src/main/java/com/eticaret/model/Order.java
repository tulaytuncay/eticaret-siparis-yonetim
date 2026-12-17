package com.eticaret.model;

import com.eticaret.pattern.state.OrderAction;
import com.eticaret.pattern.state.OrderState;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * State deseninde "Context" sinifi.
 *
 * Order, mevcut durumunu bir OrderState nesnesinde tutar ve durum degistiren her istegi
 * (onayla, hazirla, kargola, teslim et, iptal et) o anki durum nesnesine DEVREDER.
 * Order'in icinde "if (status == ...)" yoktur; hangi islemin gecerli oldugunu durum sinifi bilir.
 */
public class Order {

    private int id;
    private int customerId;
    private String customerName;
    private LocalDateTime orderDate;
    private OrderState state;
    private BigDecimal subtotal;
    private BigDecimal paymentFee;
    private BigDecimal totalAmount;
    private String shippingAddress;
    private String paymentMethod;
    private String paymentStatus;
    private List<OrderItem> items = new ArrayList<>();

    // ---- State desenine devredilen islemler ----
    public void confirm() { state.confirm(this); }
    public void prepare() { state.prepare(this); }
    public void ship() { state.ship(this); }
    public void deliver() { state.deliver(this); }
    public void cancel() { state.cancel(this); }

    /** Arayuzdeki butonlardan gelen eylemi uygular (eylem -> ilgili durum metodu). */
    public void perform(OrderAction action) {
        action.applyTo(state, this);
    }

    public boolean isCancellableByCustomer() {
        return state.isCancellableByCustomer();
    }

    public List<OrderAction> getAvailableActions() {
        return state.getAvailableActions();
    }

    public OrderStatus getStatus() {
        return state.getStatus();
    }

    /** Yalnizca durum siniflari tarafindan cagrilir. */
    public void setState(OrderState state) {
        this.state = state;
    }

    public OrderState getState() { return state; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getCustomerId() { return customerId; }
    public void setCustomerId(int customerId) { this.customerId = customerId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public BigDecimal getPaymentFee() { return paymentFee; }
    public void setPaymentFee(BigDecimal paymentFee) { this.paymentFee = paymentFee; }
    public BigDecimal getTotalAmount() { return totalAmount; }
    public void setTotalAmount(BigDecimal totalAmount) { this.totalAmount = totalAmount; }
    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }
}
