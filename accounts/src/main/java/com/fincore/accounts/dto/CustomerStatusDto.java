package com.fincore.accounts.dto;

import com.fincore.accounts.constants.CustomerStatus;
import jakarta.validation.constraints.NotBlank;

public record CustomerStatusDto(@NotBlank(message = "Please send valid status")
                                CustomerStatus status) {
}
