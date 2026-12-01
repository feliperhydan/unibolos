package uniesp.unibolos.internal.historico.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uniesp.unibolos.internal.historico.dto.HistoricoResponse;
import uniesp.unibolos.internal.historico.service.HistoricoService;

@RestController
@RequestMapping("/encomendas/{idEncomenda}/historico")
@RequiredArgsConstructor
public class HistoricoController {
    private final HistoricoService historicoService;

    @GetMapping
    public ResponseEntity<Page<HistoricoResponse>> listar(
            @PathVariable Long idEncomenda,
            @PageableDefault(size = 20, sort = {"dataRegistro", "id_historico"},
                    direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(historicoService.listarPorEncomenda(idEncomenda, pageable));
    }
}
