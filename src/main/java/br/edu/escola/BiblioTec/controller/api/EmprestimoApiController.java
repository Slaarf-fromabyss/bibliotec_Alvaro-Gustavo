
package br.edu.escola.BiblioTec.controller.api;

import br.edu.escola.BiblioTec.dto.EmprestimoRequest;
import br.edu.escola.BiblioTec.dto.EmprestimoResponse;
import br.edu.escola.BiblioTec.dto.ErroResponse;
import br.edu.escola.BiblioTec.service.RegraNegocioException;
import br.edu.escola.BiblioTec.model.Emprestimo;
import br.edu.escola.BiblioTec.service.EmprestimoService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/emprestimos")
public class EmprestimoApiController {

    private final EmprestimoService emprestimoService;

    public EmprestimoApiController(EmprestimoService emprestimoService) {
        this.emprestimoService = emprestimoService;
    }

    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody EmprestimoRequest request) {
        try {
            Emprestimo emprestimo = emprestimoService.registrar(
                    request.livroId(),
                    request.leitorId()
            );

            URI local = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(emprestimo.getId())
                    .toUri();

            return ResponseEntity
                    .created(local)
                    .body(EmprestimoResponse.de(emprestimo));

        } catch (RegraNegocioException ex) {
            return erro(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
        }
    }

    @PatchMapping("/{id}/devolucao")
    public ResponseEntity<?> devolver(@PathVariable Long id) {

        if (!emprestimoService.existe(id)) {
            return ResponseEntity.notFound().build();
        }

        try {
            Emprestimo emprestimo = emprestimoService.devolver(id);

            return ResponseEntity.ok(
                    EmprestimoResponse.de(emprestimo)
            );

        } catch (RegraNegocioException ex) {
            return erro(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage());
        }
    }

    @GetMapping("/atrasados")
    public List<EmprestimoResponse> listarAtrasados() {
        return emprestimoService.listarAtrasados()
                .stream()
                .map(EmprestimoResponse::de)
                .toList();
    }

    private ResponseEntity<ErroResponse> erro(
            HttpStatus status,
            String mensagem
    ) {
        return ResponseEntity
                .status(status)
                .body(ErroResponse.de(status, mensagem));
    }
}
