package com.example.oopworld.theater.domain;

import lombok.Value;

@Value
public class Audience {

    Bag bag;

    public boolean hasInvitation() {
        return this.bag.hasInvitation();
    }

    public void buyTicket(Ticket ticket) {
        this.bag.minusAmount(ticket.getFee());
        this.bag.setTicket(ticket);
    }

}
