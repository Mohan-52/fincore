package com.fincore.cards.service.impl;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PinEncoder {
    private final PasswordEncoder encoder=new BCryptPasswordEncoder();

    public String encode(String pin){
        return encoder.encode(pin);
    }

    public boolean matches(String pin, String hashPin){
        return encoder.matches(pin, hashPin);
    }
}
