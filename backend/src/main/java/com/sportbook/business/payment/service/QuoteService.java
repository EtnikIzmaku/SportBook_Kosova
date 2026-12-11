package com.sportbook.business.payment.service;

import com.sportbook.business.payment.model.Quote;
import java.time.LocalDateTime;

public interface QuoteService {

    Quote calculateQuote(int courtID, LocalDateTime start, LocalDateTime end);
}
