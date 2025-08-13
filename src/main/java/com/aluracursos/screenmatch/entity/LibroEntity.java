package src.main.java.com.aluracursos.screenmatch.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(
        name = "libros",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_libro_titulo", columnNames = {"titulo"})
        }
)
public class LibroEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String titulo;

    private String subtitulo;

    private String isbn;

    private Integer anio;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "libros_autores",
            joinColumns = @JoinColumn(name = "libro_id"),
            inverseJoinColumns = @JoinColumn(name = "autor_id")
    )
    private Set<Autor> autores = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_id")
    private Categoria categoria;

    public LibroEntity() {}

    public LibroEntity(String titulo, String subtitulo, String isbn, Integer anio) {
        this.titulo = titulo;
        this.subtitulo = subtitulo;
        this.isbn = isbn;
        this.anio = anio;
    }


    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getSubtitulo() { return subtitulo; }
    public void setSubtitulo(String subtitulo) { this.subtitulo = subtitulo; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }
    public Integer getAnio() { return anio; }
    public void setAnio(Integer anio) { this.anio = anio; }
    public Set<Autor> getAutores() { return autores; }
    public void setAutores(Set<Autor> autores) { this.autores = autores; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    @Override
    public String toString() {
        return "Libro{" +
                "id=" + id +
                ", titulo='" + titulo + '\'' +
                ", subtitulo='" + (subtitulo == null ? "" : subtitulo) + '\'' +
                ", isbn='" + (isbn == null ? "" : isbn) + '\'' +
                ", anio=" + anio +
                ", categoria=" + (categoria != null ? categoria.getNombre() : "null") +
                ", autores=" + (autores != null ? autores.stream().map(Autor::getNombre).toList() : "[]") +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof LibroEntity that)) return false;
        return Objects.equals(titulo.toLowerCase(), that.titulo != null ? that.titulo.toLowerCase() : null);
    }

    @Override
    public int hashCode() {
        return Objects.hash(titulo != null ? titulo.toLowerCase() : null);
    }
}

