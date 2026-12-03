package com.github.dionathanpassos.b3_wallet_api.domain.portfoliosnapshot;

import ch.qos.logback.core.testUtil.MockInitialContext;
import com.github.dionathanpassos.b3_wallet_api.domain.account.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface PortfolioSnapshotRepository extends JpaRepository<PortfolioSnapshot, Long> {
    boolean existsBySnapshotDateAndAccount(LocalDate snapshotDate, Account account);

    Optional<PortfolioSnapshot> findBySnapshotDateAndAccount(LocalDate snapshotDate, Account account);


    Optional<PortfolioSnapshot> findFirstByAccountOrderBySnapshotDateDesc(Account account);
}
