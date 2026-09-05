package com.fincore.cards.controller;

import com.fincore.cards.dto.*;
import com.fincore.cards.service.ICardsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cards")
@RequiredArgsConstructor
public class CardController {
    private final ICardsService cardsService;

    @PostMapping("/issue")
    public ResponseEntity<CardResponse> issueCard(@RequestBody @Valid CardIssuanceRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(cardsService.issueCard(request));
    }

    @PostMapping("/{cardNumber}/activate")
    public ResponseEntity<ResponseDto> activateCard(@PathVariable String cardNumber){
        cardsService.activateCard(cardNumber);
        return new ResponseEntity<>(new ResponseDto(HttpStatus.OK.getReasonPhrase(), "Card Successfully activated"), HttpStatus.OK);
    }

    @GetMapping("/{cardNumber}/details")
    public ResponseEntity<CardResponse> getCardDetails(@PathVariable String cardNumber){
        return ResponseEntity.ok(cardsService.getCardDetails(cardNumber));
    }

    @GetMapping("/customer/{customerId}")
    public ResponseEntity<CardResponse> getCardDetailsByCustomer(@PathVariable Long customerId){
        return ResponseEntity.ok(cardsService.getCardDetailsByCustomer(customerId));
    }

    @PutMapping("/{cardNumber}/status")
    public ResponseEntity<CardResponse> updateCardStatus(@PathVariable String cardNumber, @RequestBody CardStatusRequestDto request){
        return ResponseEntity.ok(cardsService.updateCardStatus(request.status(), cardNumber));
    }

    @PostMapping("/set-pin")
    public ResponseEntity<ResponseDto> setPin(@Valid @RequestBody SetPinRequestDto request){
        cardsService.setPin(request);
        return ResponseEntity.ok(new ResponseDto(HttpStatus.OK.getReasonPhrase(), "Pin Successfully set"));
    }

    @PutMapping("/update-pin")
    public ResponseEntity<ResponseDto> updatePin(@Valid @RequestBody ChangePinRequestDto requestDto){
        cardsService.changePin(requestDto);
        return ResponseEntity.ok(new ResponseDto(HttpStatus.OK.getReasonPhrase(), "Pin Successfully Updated"));

    }
}
