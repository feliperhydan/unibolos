package uniesp.unibolos.internal.encomenda.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uniesp.unibolos.internal.encomenda.dto.*;
import uniesp.unibolos.internal.encomenda.service.EncomendaService;

@RestController
@RequestMapping("/encomendas")
@RequiredArgsConstructor
public class EncomendaController {

    private final EncomendaService encomendaService;

    @PostMapping
    public ResponseEntity<EncomendaResumoResponse> criar(@Valid @RequestBody CriarEncomendaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(encomendaService.criarEncomenda(request));
    }

    @GetMapping
    public ResponseEntity<Page<EncomendaResumoResponse>> listar(
            @ModelAttribute EncomendaFiltro filtro,
            @PageableDefault(size = 10, sort = "dataPedido", direction = Sort.Direction.DESC)
            Pageable pageable) {
        return ResponseEntity.ok(encomendaService.listar(filtro, pageable));
    }

    @GetMapping("/atrasadas")
    public ResponseEntity<Page<EncomendaResumoResponse>> listarAtrasadas(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(encomendaService.listarAtrasadas(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EncomendaResumoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(encomendaService.buscarEncomendaPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EncomendaResumoResponse> atualizar(
            @PathVariable Long id, @Valid @RequestBody AtualizarEncomendaRequest request) {
        return ResponseEntity.ok(encomendaService.atualizarEncomenda(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<EncomendaResumoResponse> atualizarStatus(
            @PathVariable Long id, @Valid @RequestBody AtualizarStatusEncomendaRequest request) {
        return ResponseEntity.ok(encomendaService.atualizarStatus(id, request));
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<EncomendaResumoResponse> cancelar(
            @PathVariable Long id, @Valid @RequestBody CancelarEncomendaRequest request) {
        return ResponseEntity.ok(encomendaService.cancelarEncomenda(id, request));
    }
}
