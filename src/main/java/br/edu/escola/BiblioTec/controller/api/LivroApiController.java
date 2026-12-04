
package br.edu.escola.BiblioTec.controller.api;

import br.edu.escola.BiblioTec.dto.ErroResponse;
import br.edu.escola.BiblioTec.dto.LivroRequest;
import br.edu.escola.BiblioTec.dto.LivroResponse;
import br.edu.escola.BiblioTec.model.Categoria;
import br.edu.escola.BiblioTec.model.Livro;
import br.edu.escola.BiblioTec.service.CategoriaService;
import br.edu.escola.BiblioTec.service.LivroService;
import br.edu.escola.BiblioTec.service.RegraNegocioException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/livros")
public class LivroApiController {

    private final LivroService livroService;
    private final CategoriaService categoriaService;

    public LivroApiController(
            LivroService livroService,
            CategoriaService categoriaService) {
        this.livroService = livroService;
        this.categoriaService = categoriaService;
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
            return ResponseEntity.ok(LivroResponse.de(livro));

        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping
    public ResponseEntity<?> criar(
            @RequestBody LivroRequest req) {

        try {
            Livro livro = montar(new Livro(), req);
            livro = livroService.salvar(livro);

            URI local = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(livro.getId())
                    .toUri();

            return ResponseEntity.created(local)
                    .body(LivroResponse.de(livro));

        } catch (RegraNegocioException e) {
            return erro(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());

        } catch (IllegalArgumentException e) {
            return erro(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizar(
            @PathVariable Long id,
            @RequestBody LivroRequest req) {

        try {
            livroService.buscarPorId(id);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }

        try {
            Livro livro = new Livro();
            livro.setId(id);

            montar(livro, req);
            livro = livroService.salvar(livro);

            return ResponseEntity.ok(LivroResponse.de(livro));

        } catch (RegraNegocioException e) {
            return erro(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());

        } catch (IllegalArgumentException e) {
            return erro(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> excluir(@PathVariable Long id) {

        try {
            livroService.buscarPorId(id);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }

        try {
            livroService.excluir(id);
            return ResponseEntity.noContent().build();

        } catch (RegraNegocioException e) {
            return erro(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
        }
    }

    private Livro montar(Livro livro, LivroRequest req) {

        Categoria categoria =
                categoriaService.buscarPorId(req.categoriaId());

        livro.setTitulo(req.titulo());
        livro.setAutor(req.autor());
        livro.setIsbn(req.isbn());
        livro.setAnoPublicacao(req.anoPublicacao());
        livro.setQuantidadeTotal(req.quantidadeTotal());
        livro.setCategoria(categoria);

        return livro;
    }

    private ResponseEntity<ErroResponse> erro(
            HttpStatus status,
            String mensagem) {

        return ResponseEntity.status(status)
                .body(ErroResponse.de(status, mensagem));
    }
}
