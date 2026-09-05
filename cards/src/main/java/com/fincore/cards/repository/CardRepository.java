package com.fincore.cards.repository;

import com.fincore.cards.constants.CardType;
import com.fincore.cards.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;


public interface CardRepository extends JpaRepository<Card, Long> {

    boolean existsByAccountIdAndCardType(Long accountID, CardType type);

    Optional<Card> findByCardNumber(String cardNumber);

    Optional<Card> findByCustomerId(Long customerId);

    @Query(value = "SELECT nextval('card_number_sequence')", nativeQuery = true)
    Long getNextCardSequence();
}
