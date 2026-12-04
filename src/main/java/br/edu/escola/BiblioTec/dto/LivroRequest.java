
package br.edu.escola.BiblioTec.dto;

public record LivroRequest(
        String titulo,
        String autor,
        String isbn,
        Integer anoPublicacao,
        Integer quantidadeTotal,
        Long categoriaId) {
}
