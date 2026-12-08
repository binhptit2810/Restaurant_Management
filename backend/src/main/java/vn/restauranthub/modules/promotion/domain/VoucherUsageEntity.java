package vn.restauranthub.modules.promotion.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import vn.restauranthub.common.persistence.AppendOnlyEntity;

@Entity
@Table(name = "voucher_usages")
public class VoucherUsageEntity extends AppendOnlyEntity {

    @Column(name = "voucher_id", nullable = false)
    private Long voucherId;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "customer_id")
    private Long customerId;

    @Column(name = "discount_applied", nullable = false)
    private long discountApplied;

    public Long getVoucherId() {
        return voucherId;
    }

    public void setVoucherId(Long voucherId) {
        this.voucherId = voucherId;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public long getDiscountApplied() {
        return discountApplied;
    }

    public void setDiscountApplied(long discountApplied) {
        this.discountApplied = discountApplied;
    }
}
