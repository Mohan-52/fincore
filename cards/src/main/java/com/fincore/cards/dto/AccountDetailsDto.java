package com.fincore.cards.dto;



public record AccountDetailsDto(
   AccountsResponseDto account,
   CustomerDto customer
) {}
