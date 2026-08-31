package com.fincore.accounts.mapper;


import com.fincore.accounts.constants.AccountStatus;
import com.fincore.accounts.dto.AccountsResponseDto;
import com.fincore.accounts.dto.CreateAccountRequestDto;
import com.fincore.accounts.entity.Accounts;

public class AccountsMapper {

    public static Accounts mapToAccounts(CreateAccountRequestDto request, Accounts accounts){
        accounts.setCustomerId(request.customerId());
        accounts.setAccountNumber("TEMP1");
        accounts.setAccountType(request.accountType());
        accounts.setStatus(AccountStatus.ACTIVE);
        accounts.setCurrentBalance(0L);
        accounts.setReservedAmount(0L);
        accounts.setCurrency(request.currency());
        return accounts;
    }

    public static AccountsResponseDto mapTODto(Accounts accounts){
        AccountsResponseDto response=new AccountsResponseDto(
                accounts.getId(),
                accounts.getAccountNumber(),
                accounts.getCustomerId(),
                accounts.getAccountType(),
                accounts.getStatus(),
                accounts.getCurrentBalance()-accounts.getReservedAmount(),
                accounts.getCurrency());

        return response;
    }

}
