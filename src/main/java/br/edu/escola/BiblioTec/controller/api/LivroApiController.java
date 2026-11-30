
package br.edu.escola.BiblioTec.controller.api;

import br.edu.escola.BiblioTec.dto.LivroResponse;
import br.edu.escola.BiblioTec.model.Livro;
import br.edu.escola.BiblioTec.service.LivroService;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/livros")
public class LivroApiController {

    private final LivroService livroService;

    public LivroApiController(LivroService livroService) {
        this.livroService = livroService;
    }

    @GetMapping
    public List<LivroResponse> listar() {
        return livroService.listarTodos()
                .stream()
                .map(LivroResponse::de)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<LivroResponse> buscar(
            @PathVariable Long id) {

        try {
            Livro livro = livroService.buscarPorId(id);

            return ResponseEntity.ok(
                    LivroResponse.de(livro)
            );

        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
