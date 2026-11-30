
package uniesp.unibolos.internal.encomenda.controller;

import uniesp.unibolos.internal.encomenda.dto.AtualizarEncomendaRequest;
import uniesp.unibolos.internal.encomenda.dto.AtualizarStatusEncomendaRequest;
import uniesp.unibolos.internal.encomenda.dto.CriarEncomendaRequest;
import uniesp.unibolos.internal.encomenda.dto.EncomendaResumoResponse;
import uniesp.unibolos.internal.encomenda.service.EncomendaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("encomendas")
@RequiredArgsConstructor
public class EncomendaController {

    private final EncomendaService encomendaService;

    @PostMapping
    public ResponseEntity<EncomendaResumoResponse> criar(
            @Valid @RequestBody CriarEncomendaRequest request) {

        EncomendaResumoResponse response = encomendaService.criarEncomenda(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/atrasadas")
    public ResponseEntity<Page<EncomendaResumoResponse>> listarAtrasadas(
            @PageableDefault(size = 10) Pageable pageable) {

        Page<EncomendaResumoResponse> page = encomendaService.listarAtrasadas(pageable);

        return ResponseEntity.ok(page);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EncomendaResumoResponse> buscarPorId(@PathVariable Long id) {

        EncomendaResumoResponse response = encomendaService.buscarEncomendaPorId(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<Page<EncomendaResumoResponse>> listarTodos(
            @PageableDefault(size = 10) Pageable pageable) {

        Page<EncomendaResumoResponse> page = encomendaService.listarTodos(pageable);

        return ResponseEntity.ok(page);
    }

    @PutMapping("/{id}")
    public ResponseEntity<EncomendaResumoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarEncomendaRequest request) {

        EncomendaResumoResponse response = encomendaService.atualizarEncomenda(id, request);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<EncomendaResumoResponse> atualizarStatus(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarStatusEncomendaRequest request) {

        EncomendaResumoResponse response = encomendaService.atualizarStatus(id, request);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/cancelar")
    public ResponseEntity<EncomendaResumoResponse> cancelar(@PathVariable Long id) {

        EncomendaResumoResponse response = encomendaService.cancelarEncomenda(id);

        return ResponseEntity.ok(response);
    }

}
