package com.github.dionathanpassos.b3_wallet_api.domain.portfoliosnapshot;

import com.github.dionathanpassos.b3_wallet_api.domain.account.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;

import java.util.List;

public interface PortfolioSnapshotItemRepository extends JpaRepository<PortfolioSnapshotItem, Long> {
    void deleteAllBySnapshot(PortfolioSnapshot portfolioSnapshot);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    void deleteAllBySnapshotIn(List<PortfolioSnapshot> snapshots);
}
