package com.fincore.accounts.dto;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "fincore.transaction-limits")
public record FinCoreTransactionLimits(
        AccountLimit savings,
        AccountLimit current
){}
