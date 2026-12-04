
package br.edu.escola.BiblioTec.service;

import br.edu.escola.BiblioTec.model.*;
import br.edu.escola.BiblioTec.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmprestimoService {

    private final EmprestimoRepository emprestimoRepository;
    private final LivroRepository livroRepository;
    private final LeitorRepository leitorRepository;

    public EmprestimoService(
            EmprestimoRepository emprestimoRepository,
            LivroRepository livroRepository,
            LeitorRepository leitorRepository) {
        this.emprestimoRepository = emprestimoRepository;
        this.livroRepository = livroRepository;
        this.leitorRepository = leitorRepository;
    }

    public List<Emprestimo> listarTodos() {
        return emprestimoRepository.findAllByOrderByDataEmprestimoDescIdDesc();
    }

    @Transactional
    public Emprestimo registrar(Long livroId, Long leitorId) {

        Livro livro = livroRepository.findById(livroId)
                .orElseThrow(() -> new RegraNegocioException("Livro não encontrado."));

        Leitor leitor = leitorRepository.findById(leitorId)
                .orElseThrow(() -> new RegraNegocioException("Leitor não encontrado."));

        long emprestimosAtivos =
                emprestimoRepository.countByLeitor_IdAndStatus(
                        leitorId, StatusEmprestimo.ATIVO);

        if (emprestimosAtivos >= 3) {
            throw new RegraNegocioException(
                    "O leitor já possui 3 empréstimos ativos.");
        }

        if (livro.getQuantidadeDisponivel() <= 0) {
            throw new RegraNegocioException(
                    "Não há exemplares disponíveis deste livro.");
        }

        livro.setQuantidadeDisponivel(
                livro.getQuantidadeDisponivel() - 1);

        livroRepository.save(livro);

        Emprestimo emprestimo = new Emprestimo();
        emprestimo.setLivro(livro);
        emprestimo.setLeitor(leitor);
        emprestimo.setDataEmprestimo(LocalDate.now());
        emprestimo.setDataPrevistaDevolucao(LocalDate.now().plusDays(7));
        emprestimo.setStatus(StatusEmprestimo.ATIVO);

        return emprestimoRepository.save(emprestimo);
    }

    @Transactional
    public Emprestimo devolver(Long id) {

        Emprestimo emprestimo = emprestimoRepository.findById(id)
                .orElseThrow(() -> new RegraNegocioException(
                        "Empréstimo não encontrado."));

        if (emprestimo.getStatus() == StatusEmprestimo.DEVOLVIDO) {
            throw new RegraNegocioException(
                    "Este empréstimo já foi devolvido.");
        }

        emprestimo.setStatus(StatusEmprestimo.DEVOLVIDO);
        emprestimo.setDataDevolucao(LocalDate.now());

        Livro livro = emprestimo.getLivro();
        livro.setQuantidadeDisponivel(
                livro.getQuantidadeDisponivel() + 1);

        livroRepository.save(livro);

        return emprestimoRepository.save(emprestimo);
    }

    public List<Emprestimo> listarAtrasados() {
        return emprestimoRepository.buscarAtrasados(
                StatusEmprestimo.ATIVO,
                LocalDate.now()
        );
    }

    public List<Emprestimo> listarAtivos() {
        return emprestimoRepository
                .findAllByStatusOrderByDataEmprestimoDescIdDesc(
                        StatusEmprestimo.ATIVO
                );
    }

    public List<Emprestimo> listarDevolvidos() {
        return emprestimoRepository
                .findAllByStatusOrderByDataEmprestimoDescIdDesc(
                        StatusEmprestimo.DEVOLVIDO
                );
    }


    public boolean existe(Long id) {
        return emprestimoRepository.existsById(id);
    }
}
