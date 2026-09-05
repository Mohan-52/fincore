package com.fincore.accounts.dto;

public record AccountDetailsDto(
   AccountsResponseDto account,
   CustomerDto customer
) {}
