package com.github.dionathanpassos.b3_wallet_api.domain.transaction;

import com.github.dionathanpassos.b3_wallet_api.domain.transaction.dto.TransactionResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface TransactionMapper {

    @Mapping(target = "accountId", source = "account.id")
    @Mapping(target = "accountName", source = "account.name")
    @Mapping(target = "assetId", source = "asset.id")
    @Mapping(target = "ticker", source = "asset.ticker")
    @Mapping(target = "logoUrl", source = "asset.logoUrl")
    TransactionResponseDTO fromEntity(Transaction transaction);
}
