package com.sportbook.api.controller;

import com.sportbook.service.QuoteService;
import com.sportbook.api.dto.QuoteRequest;
import com.sportbook.api.dto.QuoteResponse;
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
