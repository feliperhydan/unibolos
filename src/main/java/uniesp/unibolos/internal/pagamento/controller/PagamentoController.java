package uniesp.unibolos.internal.pagamento.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uniesp.unibolos.internal.pagamento.dto.PagamentoResponse;
import uniesp.unibolos.internal.pagamento.dto.AtualizarPagamentoRequest;
import uniesp.unibolos.internal.pagamento.dto.ResumoPagamentosEncomendaResponse;
import uniesp.unibolos.internal.pagamento.dto.RegistrarPagamentoRequest;
import uniesp.unibolos.internal.pagamento.service.PagamentoService;

@RestController
@RequestMapping("/pagamentos")
@RequiredArgsConstructor
public class PagamentoController {

    private final PagamentoService pagamentoService;

    @PostMapping
    public ResponseEntity<PagamentoResponse> registrar(@Valid @RequestBody RegistrarPagamentoRequest request) {
        PagamentoResponse response = pagamentoService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<PagamentoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarPagamentoRequest request) {
        return ResponseEntity.ok(pagamentoService.atualizar(id, request));
    }

    @PatchMapping("/{id}/estorno")
    public ResponseEntity<PagamentoResponse> estornar(@PathVariable Long id) {
        return ResponseEntity.ok(pagamentoService.estornar(id));
    }

    @GetMapping
    public ResponseEntity<Page<PagamentoResponse>> listarTodos(
            @PageableDefault(size = 10, sort = "dataPagamento", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(pagamentoService.listarTodos(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PagamentoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(pagamentoService.buscarPorId(id));
    }

    @GetMapping("/encomenda/{idEncomenda}")
    public ResponseEntity<Page<PagamentoResponse>> listarPorEncomenda(
            @PathVariable Long idEncomenda,
            @PageableDefault(size = 10, sort = "dataPagamento", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(pagamentoService.listarPorEncomenda(idEncomenda, pageable));
    }

    @GetMapping("/encomendas/{idEncomenda}")
    public ResponseEntity<ResumoPagamentosEncomendaResponse> resumoPorEncomenda(
            @PathVariable Long idEncomenda) {
        return ResponseEntity.ok(pagamentoService.resumoPorEncomenda(idEncomenda));
    }

    @GetMapping("/encomendas/{idEncomenda}/pagamentos")
    public ResponseEntity<Page<PagamentoResponse>> listarPagamentosDaEncomenda(
            @PathVariable Long idEncomenda,
            @PageableDefault(size = 10, sort = "dataPagamento", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(pagamentoService.listarPorEncomenda(idEncomenda, pageable));
    }
}
