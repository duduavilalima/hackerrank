package com.example.hackerrank.practice.api.trades.controller;

import java.util.List;

import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.hackerrank.practice.api.trades.dto.PageResponse;
import com.example.hackerrank.practice.api.trades.dto.TradeRequest;
import com.example.hackerrank.practice.api.trades.dto.TradeResponse;
import com.example.hackerrank.practice.api.trades.service.TradeService;

import jakarta.validation.Valid;

/**
 * S01–S03 — Endpoints da Trades API.
 *
 * <table>
 *   <caption>Contrato</caption>
 *   <tr><th>Método</th><th>Path</th><th>Sucesso</th><th>Erros</th></tr>
 *   <tr><td>POST</td><td>/trades</td><td>201 + corpo criado</td><td>400</td></tr>
 *   <tr><td>GET</td><td>/trades[?type=&amp;user_id=]</td><td>200, ordenado por id asc</td><td>—</td></tr>
 *   <tr><td>GET</td><td>/trades/{id}</td><td>200</td><td>404</td></tr>
 *   <tr><td>GET</td><td>/trades/page?page=&amp;size=&amp;sort=</td><td>200 (S03)</td><td>400</td></tr>
 *   <tr><td>PUT/PATCH/DELETE</td><td>/trades/{id}</td><td>—</td><td>405 sempre</td></tr>
 * </table>
 *
 * @see <a href="../../../../../../../../../../../docs/hackerrank-pratica.md#s01--trades-api--45-min">Enunciado S01</a>
 * @see <a href="../../../../../../../../../../../docs/hackerrank-pratica.md#s03--paginação-e-ordenação--20-min">Enunciado S03</a>
 */
@RestController
@RequestMapping("/trades")
public class TradeController {

    private final TradeService service;

    public TradeController(TradeService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<TradeResponse> create(@Valid @RequestBody TradeRequest request) {
        TradeResponse created = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    public List<TradeResponse> list(
            @RequestParam(required = false) String type,
            @RequestParam(name = "user_id", required = false) Long userId) {
        return service.list(type, userId);
    }

    @GetMapping("/{id}")
    public TradeResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/page")
    public PageResponse<TradeResponse> page(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id,asc") String sort) {
        return service.page(page, size, sort);
    }

    /**
     * S01 — PUT/PATCH/DELETE respondem sempre 405, com o header {@code Allow: GET}.
     *
     * <p>S02: o corpo também é um ProblemDetail, como todas as outras respostas de erro.
     * Sem este mapping o Spring daria 405 sozinho; deixá-lo explícito documenta a regra.
     */
    @RequestMapping(value = "/{id}", method = {RequestMethod.PUT, RequestMethod.PATCH, RequestMethod.DELETE})
    public ResponseEntity<ProblemDetail> notAllowed(@PathVariable Long id) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.METHOD_NOT_ALLOWED,
                "Trades cannot be updated or deleted");
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).allow(HttpMethod.GET).body(problem);
    }
}
