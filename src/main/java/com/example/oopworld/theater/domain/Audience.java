package com.example.oopworld.theater.domain;

import java.math.BigDecimal;

import lombok.Value;

@Value
public class Audience {

    Bag bag;

    public boolean hasInvitation() {
        return this.bag.hasInvitation();
    }

    public BigDecimal buyTicket(Ticket ticket) {
        if (bag.hasInvitation()) {
            bag.removeInvitation();
            bag.setTicket(ticket);
            return BigDecimal.ZERO;
        }
        this.bag.minusAmount(ticket.getFee());
        this.bag.setTicket(ticket);
        return ticket.getFee();
    }

}
