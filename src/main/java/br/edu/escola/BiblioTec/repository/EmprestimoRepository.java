package br.edu.escola.BiblioTec.repository;

import br.edu.escola.BiblioTec.model.Emprestimo;
import br.edu.escola.BiblioTec.model.StatusEmprestimo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface EmprestimoRepository extends JpaRepository<Emprestimo, Long> {

    List<Emprestimo> findAllByOrderByDataEmprestimoDescIdDesc();

    long countByLeitor_IdAndStatus(Long leitorId, StatusEmprestimo status);

    long countByLivroIdAndStatus(Long livroId, StatusEmprestimo status);

    @Query("""
            select e from Emprestimo e
            where e.status = :status
              and e.dataPrevistaDevolucao < :hoje
            order by e.dataPrevistaDevolucao asc, e.id asc
            """)
    List<Emprestimo> buscarAtrasados(
            @Param("status") StatusEmprestimo status,
            @Param("hoje") LocalDate hoje
    );

    List<Emprestimo> findAllByStatusOrderByDataEmprestimoDescIdDesc(
            StatusEmprestimo status
    );

    long countByLivro_Id(Long livroId);

    long countByLeitor_Id(Long leitorId);
}