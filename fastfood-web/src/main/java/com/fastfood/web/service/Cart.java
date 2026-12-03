package com.fastfood.web.service;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/** Giỏ hàng trong session. */
public class Cart implements Serializable {
    private final List<CartLine> lines = new ArrayList<>();

    public List<CartLine> getLines() { return lines; }

    public boolean isEmpty() { return lines.isEmpty(); }

    public void add(String itemType, Long refId, String name, long unitPrice, int quantity) {
        for (CartLine l : lines) {
            if (l.getItemType().equals(itemType) && l.getRefId().equals(refId)) {
                l.setQuantity(Math.min(99, l.getQuantity() + quantity));
                return;
            }
        }
        lines.add(new CartLine(itemType, refId, name, unitPrice, quantity));
    }

    public void remove(String itemType, Long refId) {
        lines.removeIf(l -> l.getItemType().equals(itemType) && l.getRefId().equals(refId));
    }

    public long getTotal() {
        return lines.stream().mapToLong(CartLine::getSubtotal).sum();
    }

    public void clear() { lines.clear(); }
}
