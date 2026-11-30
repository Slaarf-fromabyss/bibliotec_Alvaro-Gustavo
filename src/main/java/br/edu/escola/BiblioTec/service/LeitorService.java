
package br.edu.escola.BiblioTec.service;

import br.edu.escola.BiblioTec.model.Leitor;
import br.edu.escola.BiblioTec.repository.LeitorRepository;
import br.edu.escola.BiblioTec.repository.EmprestimoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeitorService {

    private final LeitorRepository leitorRepository;
    private final EmprestimoRepository emprestimoRepository;

    public LeitorService(
            LeitorRepository leitorRepository,
            EmprestimoRepository emprestimoRepository) {
        this.leitorRepository = leitorRepository;
        this.emprestimoRepository = emprestimoRepository;
    }

    public List<Leitor> listarTodos() {
        return leitorRepository.findAllByOrderByNomeAsc();
    }

    public Leitor buscarPorId(Long id) {
        return leitorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Leitor não encontrado"));
    }

    public Leitor salvar(Leitor leitor) {

        leitor.setNome(leitor.getNome().trim());
        leitor.setMatricula(leitor.getMatricula().trim());

        if (leitor.getEmail() != null) {
            leitor.setEmail(leitor.getEmail().trim());

            if (leitor.getEmail().isEmpty()) {
                leitor.setEmail(null);
            }
        }

        boolean matriculaRepetida = leitorRepository
                .findByMatricula(leitor.getMatricula())
                .filter(existente -> !existente.getId().equals(leitor.getId()))
                .isPresent();

        if (matriculaRepetida) {
            throw new IllegalArgumentException(
                    "Já existe um leitor com esta matrícula"
            );
        }

        return leitorRepository.save(leitor);
    }

    public void excluir(Long id) {
        Leitor leitor = buscarPorId(id);

        long emprestimos = emprestimoRepository.countByLeitor_Id(id);

        if (emprestimos > 0) {
            throw new RegraNegocioException(
                    "Não é possível excluir este leitor porque ele possui empréstimos registrados."
            );
        }

        leitorRepository.delete(leitor);
    }
}
