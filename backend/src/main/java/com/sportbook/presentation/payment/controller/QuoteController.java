package com.sportbook.presentation.payment.controller;

import com.sportbook.business.payment.service.QuoteService;
import com.sportbook.presentation.payment.dto.QuoteRequest;
import com.sportbook.presentation.payment.dto.QuoteResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payment/quotes")
public class QuoteController {

    private final QuoteService quoteService;

    public QuoteController(QuoteService quoteService) {
        this.quoteService = quoteService;
    }

    @PostMapping
    public QuoteResponse calculate(@Valid @RequestBody QuoteRequest request) {
        return QuoteResponse.from(quoteService.calculateQuote(request.courtID(), request.start(), request.end()));
    }
}
