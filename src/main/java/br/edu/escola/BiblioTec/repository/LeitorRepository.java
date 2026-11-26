
package br.edu.escola.BiblioTec.repository;

import br.edu.escola.BiblioTec.model.Leitor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeitorRepository extends JpaRepository<Leitor, Long> {

    List<Leitor> findAllByOrderByNomeAsc();

    Optional<Leitor> findByMatricula(String matricula);

}
