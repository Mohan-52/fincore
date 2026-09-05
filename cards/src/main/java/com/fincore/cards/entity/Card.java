package com.fincore.cards.entity;

import com.fincore.cards.constants.CardStatus;
import com.fincore.cards.constants.CardType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "cards",
        indexes = {
                @Index(name = "idx_card_account_id", columnList = "account_id"),
                @Index(name = "idx_card_customer_id", columnList = "customer_id"),
                @Index(name = "idx_card_number", columnList = "card_number")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Card extends BaseEntity{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "card_number", nullable = false, unique = true, length = 16)
    private String cardNumber;

    @Column(name = "customer_id", nullable = false)
    private Long customerId;

    @Column(name = "account_id", nullable = false)
    private Long accountId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CardType cardType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CardStatus status;

    @Column(name = "expiry_date", nullable = false)
    private LocalDate expiryDate;

    @Column(name = "daily_limit", nullable = false, precision = 19, scale = 2)
    private Long dailyLimit;

    @Column(name = "atm_enabled", nullable = false)
    private boolean atmEnabled;

    @Column(name = "online_enabled", nullable = false)
    private boolean onlineEnabled;

    @Column(name = "international_enabled", nullable = false)
    private boolean internationalEnabled;

    @Column(name = "pin_hash")
    private String pinHash;
}