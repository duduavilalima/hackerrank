package com.example.hackerrank.practice.api.trades.repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

import com.example.hackerrank.practice.api.trades.dto.TradeResponse;

/**
 * S01 — Persistência de trades em memória.
 *
 * <p>Thread-safe: o contexto Spring é compartilhado entre os testes e as requisições chegam em
 * paralelo. O {@code id} vem de um {@link AtomicLong} (nunca repete), e os trades ficam num
 * {@link ConcurrentSkipListMap}, que é concorrente e mantém as chaves ordenadas: {@code findAll}
 * já sai em ordem de {@code id} asc.
 *
 * @see <a href="../../../../../../../../../../../docs/hackerrank-pratica.md#s01--trades-api--45-min">Enunciado S01</a>
 */
@Repository
public class TradeRepository {

    private final AtomicLong sequence = new AtomicLong();
    private final ConcurrentNavigableMap<Long, TradeResponse> trades = new ConcurrentSkipListMap<>();

    /** Salva o trade e atribui um {@code id} gerado pelo servidor (qualquer id recebido é descartado). */
    public TradeResponse save(TradeResponse trade) {
        long id = sequence.incrementAndGet();
        TradeResponse saved = new TradeResponse(id, trade.type(), trade.userId(), trade.symbol(),
                trade.shares(), trade.price(), trade.timestamp());
        trades.put(id, saved);
        return saved;
    }

    public Optional<TradeResponse> findById(Long id) {
        return Optional.ofNullable(trades.get(id));
    }

    /** Todos os trades, ordenados por {@code id} asc (cópia: alterações nela não afetam o repositório). */
    public List<TradeResponse> findAll() {
        return new ArrayList<>(trades.values());
    }
}
