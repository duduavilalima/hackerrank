package com.example.threadspratica.avancado;

import java.math.BigDecimal;
import java.util.List;

/** Tipos de apoio do A02 (prontos: fazem parte do enunciado). */
public final class A02Clients {

    private A02Clients() {
    }

    public record User(long id, String name) {
    }

    public record Order(long id, BigDecimal total) {
    }

    public record Report(String userName, int orderCount, BigDecimal total) {
    }

    /** Chamada remota bloqueante. */
    @FunctionalInterface
    public interface UserClient {
        User fetch(long userId);
    }

    /** Chamada remota bloqueante. */
    @FunctionalInterface
    public interface OrderClient {
        List<Order> fetch(long userId);
    }
}
