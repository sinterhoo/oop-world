package com.example.oopworld.theater.domain;

import lombok.Value;

import java.math.BigDecimal;

@Value
public class Ticket {

    BigDecimal fee;

    public Ticket makeFree() {
        return new Ticket(BigDecimal.ZERO);
    }

}
