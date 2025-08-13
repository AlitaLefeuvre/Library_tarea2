package src.main.java.com.aluracursos.screenmatch.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "categorias", indexes = @Index(name = "ix_categoria_nombre", columnList = "nombre", unique = true))
public class Categoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, unique=true)
    private String nombre;

    public Categoria() {}
    public Categoria(String nombre) { this.nombre = nombre; }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    @Override
    public String toString() { return nombre; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Categoria that)) return false;
        return Objects.equals(nombre.toLowerCase(), that.nombre != null ? that.nombre.toLowerCase() : null);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre != null ? nombre.toLowerCase() : null);
    }
}


