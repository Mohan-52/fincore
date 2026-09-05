package com.fincore.accounts.dto;
import com.fincore.accounts.constants.CustomerStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;

import java.time.LocalDate;

public record CustomerDto(

        Long customerId,

        @NotBlank(message = "First name cannot be blank")
        String firstName,

        @NotBlank(message = "Last name cannot be blank")
        String lastName,

        @Email(message = "Please enter a valid email")
        String email,

        @Pattern(
                regexp = "^[6-9][0-9]{9}$",
                message = "Please enter a valid phone number"
        )
        String phoneNumber,

        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth,

        @NotBlank(message = "Address cannot be blank")
        String address,

        @NotBlank(message = "City cannot be blank")
        String city,

        @NotBlank(message = "State cannot be blank")
        String state,

        @Pattern(
                regexp = "^[1-9][0-9]{5}$",
                message = "Please enter a valid PIN code"
        )
        String postalCode,

        CustomerStatus status
) {}