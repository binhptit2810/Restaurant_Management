package vn.restauranthub.modules.payment.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import vn.restauranthub.common.persistence.BaseEntity;

@Entity
@Table(name = "shifts")
public class ShiftEntity extends BaseEntity {

    @Column(name = "cashier_id", nullable = false)
    private Long cashierId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private ShiftStatus status = ShiftStatus.OPEN;

    @Column(name = "opened_at", nullable = false)
    private Instant openedAt;

    @Column(name = "closed_at")
    private Instant closedAt;

    @Column(name = "opening_cash", nullable = false)
    private long openingCash;

    @Column(name = "expected_cash", nullable = false)
    private long expectedCash;

    @Column(name = "actual_cash")
    private Long actualCash;

    @Column(name = "discrepancy")
    private Long discrepancy;

    @Column(name = "note", length = 500)
    private String note;

    public Long getCashierId() {
        return cashierId;
    }

    public void setCashierId(Long cashierId) {
        this.cashierId = cashierId;
    }

    public ShiftStatus getStatus() {
        return status;
    }

    public void setStatus(ShiftStatus status) {
        this.status = status;
    }

    public Instant getOpenedAt() {
        return openedAt;
    }

    public void setOpenedAt(Instant openedAt) {
        this.openedAt = openedAt;
    }

    public Instant getClosedAt() {
        return closedAt;
    }

    public void setClosedAt(Instant closedAt) {
        this.closedAt = closedAt;
    }

    public long getOpeningCash() {
        return openingCash;
    }

    public void setOpeningCash(long openingCash) {
        this.openingCash = openingCash;
    }

    public long getExpectedCash() {
        return expectedCash;
    }

    public void setExpectedCash(long expectedCash) {
        this.expectedCash = expectedCash;
    }

    public Long getActualCash() {
        return actualCash;
    }

    public void setActualCash(Long actualCash) {
        this.actualCash = actualCash;
    }

    public Long getDiscrepancy() {
        return discrepancy;
    }

    public void setDiscrepancy(Long discrepancy) {
        this.discrepancy = discrepancy;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }
}
