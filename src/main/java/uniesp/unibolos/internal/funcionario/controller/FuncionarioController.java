package uniesp.unibolos.internal.funcionario.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import uniesp.unibolos.internal.funcionario.dto.CriarFuncionarioRequest;
import uniesp.unibolos.internal.funcionario.dto.CriarFuncionarioResponse;
import uniesp.unibolos.internal.funcionario.dto.AtualizarFuncionarioRequest;
import uniesp.unibolos.internal.funcionario.dto.FuncionarioResumoResponse;
import uniesp.unibolos.internal.funcionario.service.FuncionarioService;

@RequiredArgsConstructor
@RestController
@RequestMapping("/funcionarios")
public class FuncionarioController {

    private final FuncionarioService funcionarioService;

    @PostMapping
    public ResponseEntity<CriarFuncionarioResponse> criar(@Valid @RequestBody CriarFuncionarioRequest request) {
        CriarFuncionarioResponse response = funcionarioService.criarFuncionario(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<Page<FuncionarioResumoResponse>> listarTodos(
            @PageableDefault(size = 10, sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(funcionarioService.listarFuncionarios(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<FuncionarioResumoResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(funcionarioService.buscarPorId(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FuncionarioResumoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AtualizarFuncionarioRequest request) {
        return ResponseEntity.ok(funcionarioService.atualizarFuncionario(id, request));
    }

    @PatchMapping("/{id}/ativar")
    public ResponseEntity<FuncionarioResumoResponse> ativar(@PathVariable Long id) {
        return ResponseEntity.ok(funcionarioService.ativarFuncionario(id));
    }

    @PatchMapping("/{id}/inativar")
    public ResponseEntity<FuncionarioResumoResponse> inativar(@PathVariable Long id) {
        return ResponseEntity.ok(funcionarioService.inativarFuncionario(id));
    }
}
