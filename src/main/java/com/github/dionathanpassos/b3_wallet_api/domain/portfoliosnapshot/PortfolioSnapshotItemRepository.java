package com.github.dionathanpassos.b3_wallet_api.domain.portfoliosnapshot;

import com.github.dionathanpassos.b3_wallet_api.domain.account.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PortfolioSnapshotItemRepository extends JpaRepository<PortfolioSnapshotItem, Long> {
    void deleteAllBySnapshot(PortfolioSnapshot portfolioSnapshot);

}
