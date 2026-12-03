package com.fastfood.web.service;

import java.io.Serializable;

/** Một dòng trong giỏ hàng (lưu trong HttpSession). itemType = PRODUCT hoặc COMBO. */
public class CartLine implements Serializable {
    private final String itemType;
    private final Long refId;
    private final String name;
    private final long unitPrice;
    private int quantity;

    public CartLine(String itemType, Long refId, String name, long unitPrice, int quantity) {
        this.itemType = itemType;
        this.refId = refId;
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    public String getItemType() { return itemType; }
    public Long getRefId() { return refId; }
    public String getName() { return name; }
    public long getUnitPrice() { return unitPrice; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public long getSubtotal() { return unitPrice * quantity; }
}
