package com.example.hackerrank.practice.api.trades.service;

import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.example.hackerrank.practice.api.trades.dto.PageResponse;
import com.example.hackerrank.practice.api.trades.dto.TradeRequest;
import com.example.hackerrank.practice.api.trades.dto.TradeResponse;
import com.example.hackerrank.practice.api.trades.exception.InvalidPageRequestException;
import com.example.hackerrank.practice.api.trades.exception.TradeNotFoundException;
import com.example.hackerrank.practice.api.trades.repository.TradeRepository;

/**
 * S01/S03 — Regras de negócio da Trades API.
 *
 * @see <a href="../../../../../../../../../../../docs/hackerrank-pratica.md#s01--trades-api--45-min">Enunciado S01</a>
 * @see <a href="../../../../../../../../../../../docs/hackerrank-pratica.md#s03--paginação-e-ordenação--20-min">Enunciado S03</a>
 */
@Service
public class TradeService {

    /** S03 — Maior {@code size} aceito em {@code GET /trades/page}. */
    public static final int MAX_PAGE_SIZE = 50;

    /** S03 — Campos aceitos em {@code sort}, cada um com o seu comparador (ordem crescente). */
    private static final Map<String, Comparator<TradeResponse>> SORTABLE_FIELDS;

    static {
        Map<String, Comparator<TradeResponse>> fields = new LinkedHashMap<>();
        fields.put("id", Comparator.comparing(TradeResponse::id));
        fields.put("price", nullsLast(TradeResponse::price));
        fields.put("timestamp", nullsLast(TradeResponse::timestamp));
        SORTABLE_FIELDS = Collections.unmodifiableMap(fields);
    }

    /** Desempate estável: itens com o mesmo valor saem sempre na mesma ordem, de uma página para a outra. */
    private static final Comparator<TradeResponse> BY_ID = Comparator.comparing(TradeResponse::id);

    private final TradeRepository repository;

    public TradeService(TradeRepository repository) {
        this.repository = repository;
    }

    /** S01 — Cria o trade; o {@code id} é sempre gerado pelo servidor. */
    public TradeResponse create(TradeRequest request) {
        TradeResponse trade = new TradeResponse(null, request.type(), request.userId(), request.symbol(),
                request.shares(), request.price(), request.timestamp());
        return repository.save(trade);
    }

    /** S01 — Lista ordenada por {@code id} asc; filtros opcionais e combináveis ({@code null} = sem filtro). */
    public List<TradeResponse> list(String type, Long userId) {
        // findAll() já vem em ordem de id asc, e o filter preserva a ordem.
        return repository.findAll().stream()
                .filter(t -> type == null || type.equals(t.type()))
                .filter(t -> userId == null || userId.equals(t.userId()))
                .collect(Collectors.toList());
    }

    /** S01 — Busca por id; lança {@link com.example.hackerrank.practice.api.trades.exception.TradeNotFoundException} se não existir. */
    public TradeResponse findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new TradeNotFoundException(id));
    }

    /**
     * S03 — Página ordenada.
     *
     * @param sort no formato {@code campo,direção} (ex.: {@code price,desc}); campos aceitos:
     *             {@code id}, {@code price}, {@code timestamp}
     */
    public PageResponse<TradeResponse> page(int page, int size, String sort) {
        Comparator<TradeResponse> order = validate(page, size, sort);

        List<TradeResponse> all = repository.findAll();
        all.sort(order.thenComparing(BY_ID));

        long total = all.size();
        int totalPages = (int) ((total + size - 1) / size);   // teto de total / size
        long from = (long) page * size;                         // long: page * size pode estourar int

        List<TradeResponse> content = from >= total
                ? Collections.<TradeResponse>emptyList()
                : all.subList((int) from, (int) Math.min(from + size, total));

        return new PageResponse<>(content, page, size, total, totalPages);
    }

    /**
     * Confere {@code page}, {@code size} e {@code sort} e devolve o comparador pedido.
     * Junta todos os problemas antes de lançar, para o cliente corrigir tudo de uma vez.
     */
    private static Comparator<TradeResponse> validate(int page, int size, String sort) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (page < 0) {
            errors.put("page", "page must be greater than or equal to 0");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            errors.put("size", "size must be between 1 and " + MAX_PAGE_SIZE);
        }

        Comparator<TradeResponse> order = null;
        String[] parts = sort.split(",", -1);
        String field = parts[0].trim();
        String direction = parts.length > 1 ? parts[1].trim().toLowerCase(Locale.ROOT) : "asc";

        if (parts.length > 2) {
            errors.put("sort", "sort must be in the format field,direction");
        } else if (!SORTABLE_FIELDS.containsKey(field)) {
            errors.put("sort", "sort field must be one of " + SORTABLE_FIELDS.keySet());
        } else if (!direction.equals("asc") && !direction.equals("desc")) {
            errors.put("sort", "sort direction must be 'asc' or 'desc'");
        } else {
            Comparator<TradeResponse> ascending = SORTABLE_FIELDS.get(field);
            order = direction.equals("desc") ? ascending.reversed() : ascending;
        }

        if (!errors.isEmpty()) {
            throw new InvalidPageRequestException(errors);
        }
        return order;
    }

    /** Comparador crescente pelo campo, com {@code null} no fim (o {@code timestamp} é opcional no POST). */
    private static <T extends Comparable<? super T>> Comparator<TradeResponse> nullsLast(
            Function<TradeResponse, T> field) {
        return Comparator.comparing(field, Comparator.nullsLast(Comparator.<T>naturalOrder()));
    }
}
