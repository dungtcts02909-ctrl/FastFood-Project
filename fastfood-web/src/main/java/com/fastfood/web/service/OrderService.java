package com.fastfood.web.service;

import com.fastfood.web.model.CustomerOrder;
import com.fastfood.web.model.OrderItem;
import com.fastfood.web.model.OrderStatus;
import com.fastfood.web.model.PaymentMethod;
import com.fastfood.web.model.PaymentStatus;
import com.fastfood.web.model.User;
import com.fastfood.web.repo.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Đặt hàng, lịch sử đơn, quản lý trạng thái đơn. */
@Service
public class OrderService {

    private final OrderRepository orders;

    public OrderService(OrderRepository orders) {
        this.orders = orders;
    }

    @Transactional
    public CustomerOrder place(User user, Cart cart, String address, PaymentMethod method) {
        if (cart == null || cart.isEmpty()) {
            throw new BusinessException("Giỏ hàng trống");
        }
        if (address == null || address.isBlank()) {
            throw new BusinessException("Vui lòng nhập địa chỉ giao hàng");
        }
        if (method == null) {
            throw new BusinessException("Vui lòng chọn phương thức thanh toán");
        }
        CustomerOrder o = new CustomerOrder();
        o.setUser(user);
        o.setAddress(address.trim());
        o.setPaymentMethod(method);
        // Thanh toán mô phỏng (sandbox): không có giao dịch thật
        o.setPaymentStatus(switch (method) {
            case COD -> PaymentStatus.PENDING;
            case SANDBOX_SUCCESS -> PaymentStatus.PAID;
            case SANDBOX_FAIL -> PaymentStatus.FAILED;
        });
        cart.getLines().forEach(l -> {
            OrderItem it = new OrderItem();
            it.setItemType(l.getItemType());
            it.setRefId(l.getRefId());
            it.setName(l.getName());
            it.setUnitPrice(l.getUnitPrice());
            it.setQuantity(l.getQuantity());
            o.addItem(it);
        });
        return orders.save(o);
    }

    public List<CustomerOrder> history(Long userId) {
        return orders.findByUserIdOrderByCreatedAtDesc(userId);
    }

    /** Khách chỉ xem được đơn của chính mình. */
    public CustomerOrder findOwned(Long userId, Long orderId) {
        CustomerOrder o = orders.findById(orderId).orElseThrow(() -> new NotFoundException("Không tìm thấy đơn hàng"));
        if (!o.getUser().getId().equals(userId)) {
            throw new ForbiddenException("Bạn không có quyền xem đơn hàng này");
        }
        return o;
    }

    // ---------- Admin ----------
    public List<CustomerOrder> findAll() {
        return orders.findAllByOrderByCreatedAtDesc();
    }

    public CustomerOrder findById(Long id) {
        return orders.findById(id).orElseThrow(() -> new NotFoundException("Không tìm thấy đơn hàng"));
    }

    @Transactional
    public CustomerOrder updateStatus(Long id, OrderStatus next) {
        CustomerOrder o = findById(id);
        if (o.getStatus() == next) {
            throw new BusinessException("Đơn hàng đã ở trạng thái \"" + next.getLabel() + "\"");
        }
        if (!o.getStatus().canChangeTo(next)) {
            throw new BusinessException("Không thể chuyển từ \"" + o.getStatus().getLabel()
                    + "\" sang \"" + next.getLabel() + "\"");
        }
        o.setStatus(next);
        return orders.save(o);
    }
}
