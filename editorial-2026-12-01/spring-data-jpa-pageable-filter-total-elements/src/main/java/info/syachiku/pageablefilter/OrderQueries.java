package info.syachiku.pageablefilter;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class OrderQueries {
    private final OrderRepository orders;

    public OrderQueries(OrderRepository orders) {
        this.orders = orders;
    }

    public Page<PurchaseOrder> filterAfterPaging(Pageable pageable) {
        var page = orders.findAll(pageable);
        var visibleOrders = page.getContent().stream()
                .filter(order -> order.getStatus() == OrderStatus.OPEN)
                .toList();
        return new PageImpl<>(visibleOrders, pageable, page.getTotalElements());
    }

    public Page<PurchaseOrder> findOpenOrders(Pageable pageable) {
        return orders.findByStatus(OrderStatus.OPEN, pageable);
    }
}
