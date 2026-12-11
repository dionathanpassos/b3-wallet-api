package com.github.dionathanpassos.b3_wallet_api.domain.portfoliosnapshot;

import ch.qos.logback.core.testUtil.MockInitialContext;
import com.github.dionathanpassos.b3_wallet_api.domain.account.Account;
import com.github.dionathanpassos.b3_wallet_api.domain.dashboard.EvolutionPeriod;
import com.github.dionathanpassos.b3_wallet_api.domain.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PortfolioSnapshotRepository extends JpaRepository<PortfolioSnapshot, Long> {
    boolean existsBySnapshotDateAndAccount(LocalDate snapshotDate, Account account);

    Optional<PortfolioSnapshot> findBySnapshotDateAndAccount(LocalDate snapshotDate, Account account);


    Optional<PortfolioSnapshot> findFirstByAccountOrderBySnapshotDateDesc(Account account);

    List<PortfolioSnapshot> findAllByAccount(Account account);

    @Query("SELECT s FROM PortfolioSnapshot s " +
            "WHERE s.account.user = :user " +
            "AND (:accountId IS NULL OR s.account.id = :accountId) " +
            "AND (:startDate IS NULL OR s.snapshotDate >= :startDate)")
    List<PortfolioSnapshot> FindAllFiltered(
            @Param("user") User user,
            @Param("accountId") Long accountId,
            @Param("startDate") LocalDate startDate
            );
}
