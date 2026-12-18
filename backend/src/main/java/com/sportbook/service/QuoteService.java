package com.sportbook.service;

import com.sportbook.domain.Quote;
import java.time.LocalDateTime;

public interface QuoteService {

    Quote calculateQuote(int courtID, LocalDateTime start, LocalDateTime end);
}
