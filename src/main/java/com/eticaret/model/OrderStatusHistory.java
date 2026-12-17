package com.eticaret.model;

import java.time.LocalDateTime;

/** Bir siparisin durum degisikligi kaydi (StatusHistoryObserver tarafindan yazilir). */
public class OrderStatusHistory {

    private final OrderStatus oldStatus;
    private final OrderStatus newStatus;
    private final String changedBy;
    private final LocalDateTime changedAt;

    public OrderStatusHistory(OrderStatus oldStatus, OrderStatus newStatus, String changedBy, LocalDateTime changedAt) {
        this.oldStatus = oldStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
    }

    public OrderStatus getOldStatus() { return oldStatus; }
    public OrderStatus getNewStatus() { return newStatus; }
    public String getChangedBy() { return changedBy; }
    public LocalDateTime getChangedAt() { return changedAt; }
}
