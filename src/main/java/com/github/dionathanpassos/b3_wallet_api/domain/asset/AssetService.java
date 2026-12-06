package com.github.dionathanpassos.b3_wallet_api.domain.asset;

import com.github.dionathanpassos.b3_wallet_api.domain.asset.dto.AssetResponse;
import com.github.dionathanpassos.b3_wallet_api.domain.asset.dto.AssetResponseDTO;
import com.github.dionathanpassos.b3_wallet_api.exception.ResourceNotFoundException;
import com.github.dionathanpassos.b3_wallet_api.infra.asset.integration.AssetCatalogProvider;
import com.github.dionathanpassos.b3_wallet_api.infra.asset.integration.ExternalAssetDTO;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AssetService {

    private final AssetCatalogProvider assetCatalogProvider;
    private final AssetRepository assetRepository;
    private final AssetMapper assetMapper;

    @Transactional
    @Scheduled(cron = "0 0 12 * * MON,THU")
    public void synchronizeAssets() {
        List<ExternalAssetDTO> externalAssets = assetCatalogProvider.findAllTickers();

        externalAssets.stream()
                .filter(externalAsset -> !externalAsset.ticker().toLowerCase().endsWith("f"))
                .forEach(externalAsset -> {

                    Optional<Asset> assetOpt = assetRepository.findByTickerIgnoreCase(externalAsset.ticker());

                    if (assetOpt.isPresent()) {
                        Asset asset = assetOpt.get();

                        asset.updateAsset(
                                externalAsset.name(),
                                externalAsset.type(),
                                externalAsset.exchange(),
                                externalAsset.currency(),
                                externalAsset.sector(),
                                externalAsset.subSector(),
                                externalAsset.active(),
                                externalAsset.logoUrl()
                        );
                    } else {
                        Asset newAsset = Asset.createAsset(
                                externalAsset.ticker(),
                                externalAsset.name(),
                                externalAsset.type(),
                                externalAsset.exchange(),
                                externalAsset.currency(),
                                externalAsset.sector(),
                                externalAsset.subSector(),
                                externalAsset.active(),
                                externalAsset.logoUrl()
                        );
                        assetRepository.save(newAsset);
                    }
                });
    }

    public Page<AssetResponseDTO> findAll(
            String ticker,
            AssetType type,
            Pageable pageable
    ) {
        Page<Asset> assets = assetRepository.findAllFiltered(ticker, type, pageable);

        return assets.map(assetMapper::fromEntity);
    }

    public AssetResponseDTO findByTicker(String ticker) {
        String tickerNormalized = ticker.trim();

        Asset asset = assetRepository.findByTickerIgnoreCase(tickerNormalized)
                .orElseThrow(() -> new ResourceNotFoundException("Ativo não encontrado"));

        return assetMapper.fromEntity(asset);
    }
}
