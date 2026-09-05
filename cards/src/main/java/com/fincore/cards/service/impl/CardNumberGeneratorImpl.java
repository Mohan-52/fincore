package com.fincore.cards.service.impl;

import com.fincore.cards.repository.CardRepository;
import com.fincore.cards.service.CardNumberGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CardNumberGeneratorImpl implements CardNumberGenerator {

    private final CardRepository cardRepository;

    public String generate() {

        long sequence = cardRepository.getNextCardSequence();

        String cardNumberWithoutCheckDigit =
                String.format("520001%09d", sequence);

        int checkDigit =
                calculateLuhnCheckDigit(cardNumberWithoutCheckDigit);

        return cardNumberWithoutCheckDigit + checkDigit;
    }

    private int calculateLuhnCheckDigit(String number) {

        int sum = 0;
        boolean doubleDigit = true;

        for (int i = number.length() - 1; i >= 0; i--) {

            int digit = Character.getNumericValue(number.charAt(i));

            if (doubleDigit) {
                digit *= 2;

                if (digit > 9) {
                    digit -= 9;
                }
            }

            sum += digit;
            doubleDigit = !doubleDigit;
        }

        return (10 - (sum % 10)) % 10;
    }
}
