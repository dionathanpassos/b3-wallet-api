package com.github.dionathanpassos.b3_wallet_api.domain.asset;

import com.github.dionathanpassos.b3_wallet_api.domain.asset.dto.AssetResponse;
import com.github.dionathanpassos.b3_wallet_api.domain.asset.dto.AssetResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/assets")
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @GetMapping
    public ResponseEntity<Page<AssetResponseDTO>> findAll(
            @RequestParam(required = false) String ticker,
            @RequestParam(required = false) AssetType type,
            @PageableDefault(sort = "name", direction = Sort.Direction.ASC)Pageable pageable
            ) {

        Page<AssetResponseDTO> assets = assetService.findAll(ticker, type, pageable);

        return ResponseEntity.ok(assets);
    }

    @GetMapping("/ticker/{ticker}")
    public ResponseEntity<AssetResponseDTO> findByTicker(@PathVariable String ticker) {
        return ResponseEntity.ok(assetService.findByTicker(ticker));
    }
}
