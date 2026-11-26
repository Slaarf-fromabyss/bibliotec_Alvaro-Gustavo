
package br.edu.escola.BiblioTec.repository;

import br.edu.escola.BiblioTec.model.Emprestimo;
import br.edu.escola.BiblioTec.model.StatusEmprestimo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    List<Emprestimo> findAllByOrderByDataEmprestimoDescIdDesc();

    long countByLeitor_IdAndStatus(Long leitorId, StatusEmprestimo status);
}
