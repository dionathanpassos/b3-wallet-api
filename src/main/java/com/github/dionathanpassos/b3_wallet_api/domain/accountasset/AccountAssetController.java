package com.github.dionathanpassos.b3_wallet_api.domain.accountasset;

import com.github.dionathanpassos.b3_wallet_api.config.security.AuthenticatedUser;
import com.github.dionathanpassos.b3_wallet_api.domain.accountasset.dto.AccountAssetResponseDTO;
import com.github.dionathanpassos.b3_wallet_api.domain.asset.AssetType;
import com.github.dionathanpassos.b3_wallet_api.domain.user.User;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.Param;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/position")
public class AccountAssetController {

    private final PositionService positionService;

    @GetMapping
    public ResponseEntity<Page<AccountAssetResponseDTO>> findAll(
            @RequestParam(required = false) AssetType type,
            @RequestParam(required = false) Long accountId,
            @PageableDefault(sort = "asset.ticker", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        Page<AccountAssetResponseDTO> positions = positionService.findAll(type, accountId, pageable);

        return ResponseEntity.ok(positions);
    }


}
