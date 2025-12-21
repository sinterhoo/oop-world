package com.example.oopworld.theater.domain;

import lombok.Value;

@Value
public class TicketSeller {

    TicketOffice ticketOffice;

    public void sellTicket(Audience audience) {
        if (audience.hasInvitation()) {
            audience.buyTicket(ticketOffice.getFreeTicket());
        } else {
            audience.buyTicket(ticketOffice.getPaidTicket());
        }
    }

}
