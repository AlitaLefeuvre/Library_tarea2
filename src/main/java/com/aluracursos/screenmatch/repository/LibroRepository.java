package src.main.java.com.aluracursos.screenmatch.repository;

import com.aluracursos.screenmatch.entity.LibroEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LibroRepository extends JpaRepository<LibroEntity, Long> {
    boolean existsByTituloIgnoreCase(String titulo);
    Optional<LibroEntity> findByTituloIgnoreCase(String titulo);
    List<LibroEntity> findByTituloContainingIgnoreCase(String titulo);
}







