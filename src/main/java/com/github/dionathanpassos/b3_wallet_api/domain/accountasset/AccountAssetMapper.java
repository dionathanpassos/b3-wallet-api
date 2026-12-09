package com.github.dionathanpassos.b3_wallet_api.domain.accountasset;

import com.github.dionathanpassos.b3_wallet_api.domain.accountasset.dto.AccountAssetResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface AccountAssetMapper {

    @Mapping(target = "ticker", source = "asset.ticker")
    @Mapping(target = "logoUrl", source = "asset.logoUrl")
    @Mapping(target = "accountName", source = "account.name")
    AccountAssetResponseDTO fromEntity(AccountAsset position);
}
