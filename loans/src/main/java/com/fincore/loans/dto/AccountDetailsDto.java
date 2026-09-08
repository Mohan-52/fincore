package com.fincore.loans.dto;

public record AccountDetailsDto(
   AccountsResponseDto account,
   CustomerDto customer
) {}
