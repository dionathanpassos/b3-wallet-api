package com.github.dionathanpassos.b3_wallet_api.domain.asset;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface AssetRepository extends JpaRepository<Asset, Long> {

    Optional<Asset> findByTickerIgnoreCase(String ticker);

    @Query("SELECT a FROM Asset a " +
            "WHERE (:ticker IS NULL OR LOWER(a.ticker) LIKE LOWER(CONCAT('%', :ticker, '%'))) " +
            "AND (:type IS NULL OR a.type = :type)")
    Page<Asset> findAllFiltered(
            @Param("ticker") String ticker,
            @Param("type") AssetType type,
            Pageable pageable);
}
