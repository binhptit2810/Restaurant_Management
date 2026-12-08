package vn.restauranthub.modules.loyalty.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import vn.restauranthub.common.persistence.VersionedBaseEntity;

@Entity
@Table(name = "loyalty_accounts")
public class LoyaltyAccountEntity extends VersionedBaseEntity {

    @Column(name = "customer_id", nullable = false, unique = true)
    private Long customerId;

    @Column(name = "points_balance", nullable = false)
    private int pointsBalance;

    @Column(name = "lifetime_spend", nullable = false)
    private long lifetimeSpend;

    @Enumerated(EnumType.STRING)
    @Column(name = "tier", nullable = false, length = 30)
    private LoyaltyTier tier = LoyaltyTier.BRONZE;

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public int getPointsBalance() {
        return pointsBalance;
    }

    public void setPointsBalance(int pointsBalance) {
        this.pointsBalance = pointsBalance;
    }

    public long getLifetimeSpend() {
        return lifetimeSpend;
    }

    public void setLifetimeSpend(long lifetimeSpend) {
        this.lifetimeSpend = lifetimeSpend;
    }

    public LoyaltyTier getTier() {
        return tier;
    }

    public void setTier(LoyaltyTier tier) {
        this.tier = tier;
    }
}
