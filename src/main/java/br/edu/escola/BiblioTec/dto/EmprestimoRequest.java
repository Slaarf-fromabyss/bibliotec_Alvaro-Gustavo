
package br.edu.escola.BiblioTec.dto;

public record EmprestimoRequest(
        Long livroId,
        Long leitorId
) {
}
