package src.main.java.com.aluracursos.screenmatch.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "autores", indexes = @Index(name = "ix_autor_nombre", columnList = "nombre", unique = true))
public class Autor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nombre;

    @ManyToMany(mappedBy = "autores")
    private Set<LibroEntity> libros = new HashSet<>();

    public Autor() {}

    public Autor(String nombre) { this.nombre = nombre; }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Set<LibroEntity> getLibros() { return libros; }

    @Override
    public String toString() { return nombre; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Autor autor)) return false;
        return Objects.equals(nombre.toLowerCase(), autor.nombre != null ? autor.nombre.toLowerCase() : null);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre != null ? nombre.toLowerCase() : null);
    }
}



