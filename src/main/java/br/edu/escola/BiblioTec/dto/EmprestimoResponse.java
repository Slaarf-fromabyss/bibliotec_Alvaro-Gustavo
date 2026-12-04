
package br.edu.escola.BiblioTec.dto;

import br.edu.escola.BiblioTec.model.Emprestimo;

import java.time.LocalDate;

public record EmprestimoResponse(
        Long id,
        String livro,
        String leitor,
        LocalDate dataEmprestimo,
        LocalDate dataPrevistaDevolucao,
        LocalDate dataDevolucao,
        String status
) {
    public static EmprestimoResponse de(Emprestimo emprestimo) {
        return new EmprestimoResponse(
                emprestimo.getId(),
                emprestimo.getLivro().getTitulo(),
                emprestimo.getLeitor().getNome(),
                emprestimo.getDataEmprestimo(),
                emprestimo.getDataPrevistaDevolucao(),
                emprestimo.getDataDevolucao(),
                emprestimo.getStatus().name()
        );
    }
}
