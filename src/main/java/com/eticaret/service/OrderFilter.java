package com.eticaret.service;

import com.eticaret.model.OrderStatus;

import java.time.LocalDate;

/** Yonetici siparis listesi filtresi. Null alanlar filtrelemeye katilmaz. */
public record OrderFilter(String customerText, LocalDate fromDate, LocalDate toDate, OrderStatus status) {
}
