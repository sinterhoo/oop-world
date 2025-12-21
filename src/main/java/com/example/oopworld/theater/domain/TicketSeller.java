package com.example.oopworld.theater.domain;

import java.math.BigDecimal;

import lombok.Value;

@Value
public class TicketSeller {

    TicketOffice ticketOffice;

    public void sellTicket(Audience audience) {
        BigDecimal money = audience.buyTicket(ticketOffice.getTicket());
        ticketOffice.plusAmount(money);
    }

}
