package src.main.java.com.aluracursos.screenmatch.service;

import com.aluracursos.screenmatch.entity.Autor;
import com.aluracursos.screenmatch.entity.Categoria;
import com.aluracursos.screenmatch.entity.LibroEntity;
import com.aluracursos.screenmatch.repository.AutorRepository;
import com.aluracursos.screenmatch.repository.CategoriaRepository;
import com.aluracursos.screenmatch.repository.LibroRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.util.*;


@Service
public class LibroService {

    private final LibroRepository libroRepository;
    private final AutorRepository autorRepository;
    private final CategoriaRepository categoriaRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    public LibroService(LibroRepository libroRepository,
                        AutorRepository autorRepository,
                        CategoriaRepository categoriaRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
        this.categoriaRepository = categoriaRepository;
    }


    public List<LibroEntity> listar() {
        return libroRepository.findAll();
    }

    public Optional<LibroEntity> obtener(Long id) {
        return libroRepository.findById(id);
    }

    @Transactional
    public LibroEntity crear(LibroEntity libro, Set<String> autores, String categoriaNombre) {
        if (libroRepository.existsByTituloIgnoreCase(libro.getTitulo())) {
            // Si ya existe por título, devolvemos el existente
            return libroRepository.findByTituloIgnoreCase(libro.getTitulo()).get();
        }

        Set<Autor> autoresEnt = new HashSet<>();
        if (autores != null) {
            for (String nom : autores) {
                if (nom == null || nom.isBlank()) continue;
                Autor a = autorRepository.findByNombreIgnoreCase(nom.trim())
                        .orElseGet(() -> autorRepository.save(new Autor(nom.trim())));
                autoresEnt.add(a);
            }
        }
        libro.setAutores(autoresEnt);


        if (categoriaNombre != null && !categoriaNombre.isBlank()) {
            Categoria cat = categoriaRepository.findByNombreIgnoreCase(categoriaNombre.trim())
                    .orElseGet(() -> categoriaRepository.save(new Categoria(categoriaNombre.trim())));
            libro.setCategoria(cat);
        }

        return libroRepository.save(libro);
    }

    @Transactional
    public LibroEntity actualizar(Long id, LibroEntity data, Set<String> autores, String categoriaNombre) {
        LibroEntity l = libroRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Libro no encontrado: " + id));

        if (data.getTitulo() != null && !data.getTitulo().isBlank()) l.setTitulo(data.getTitulo());
        if (data.getSubtitulo() != null) l.setSubtitulo(data.getSubtitulo());
        if (data.getIsbn() != null) l.setIsbn(data.getIsbn());
        if (data.getAnio() != null) l.setAnio(data.getAnio());

        if (autores != null) {
            Set<Autor> nuevos = new HashSet<>();
            for (String nom : autores) {
                if (nom == null || nom.isBlank()) continue;
                Autor a = autorRepository.findByNombreIgnoreCase(nom.trim())
                        .orElseGet(() -> autorRepository.save(new Autor(nom.trim())));
                nuevos.add(a);
            }
            l.setAutores(nuevos);
        }

        if (categoriaNombre != null) {
            if (categoriaNombre.isBlank()) {
                l.setCategoria(null);
            } else {
                Categoria cat = categoriaRepository.findByNombreIgnoreCase(categoriaNombre.trim())
                        .orElseGet(() -> categoriaRepository.save(new Categoria(categoriaNombre.trim())));
                l.setCategoria(cat);
            }
        }

        return libroRepository.save(l);
    }

    public void eliminar(Long id) { libroRepository.deleteById(id); }

    public List<LibroEntity> buscarPorTitulo(String titulo) {
        return libroRepository.findByTituloContainingIgnoreCase(titulo);
    }


    @Transactional
    public void agregarManual(String titulo, String subtitulo, String isbn, Integer anio,
                              String autoresCsv, String categoriaNombre) {
        Set<String> autores = new HashSet<>();
        if (autoresCsv != null && !autoresCsv.isBlank()) {
            for (String a : autoresCsv.split(",")) autores.add(a.trim());
        }
        crear(new LibroEntity(titulo, subtitulo, isbn, anio), autores, categoriaNombre);
    }


    @Transactional
    public int actualizarDesdeGutendex(String query) {
        String url = "https://gutendex.com/books";
        if (query != null && !query.isBlank()) {
            url += "?search=" + query.replace(" ", "%20");
        }

        ResponseEntity<Map> resp = restTemplate.getForEntity(url, Map.class);
        if (!resp.getStatusCode().is2xxSuccessful() || resp.getBody() == null) {
            throw new RuntimeException("No se pudo consultar Gutendex");
        }

        Object resultsObj = resp.getBody().get("results");
        if (!(resultsObj instanceof List<?> results)) {
            return 0;
        }

        int guardados = 0;
        for (Object o : results) {
            if (!(o instanceof Map<?, ?> m)) continue;

            String titulo = safeString(m.get("title"));
            if (titulo == null || titulo.isBlank()) continue;

            String subtitulo = safeString(m.get("subtitle"));
            Integer anio = null;
            String isbn = null;


            Set<String> autores = new HashSet<>();
            Object autoresObj = m.get("authors");
            if (autoresObj instanceof List<?> la) {
                for (Object a : la) {
                    if (a instanceof Map<?, ?> am) {
                        String nombre = safeString(am.get("name"));
                        if (nombre != null && !nombre.isBlank()) autores.add(nombre);
                    }
                }
            }


            String categoriaNombre = "General";
            Object subjectsObj = m.get("subjects");
            if (subjectsObj instanceof List<?> ls && !ls.isEmpty()) {
                categoriaNombre = safeString(ls.get(0));
            } else {
                Object shelvesObj = m.get("bookshelves");
                if (shelvesObj instanceof List<?> lb && !lb.isEmpty()) {
                    categoriaNombre = safeString(lb.get(0));
                }
            }
            if (categoriaNombre == null || categoriaNombre.isBlank()) categoriaNombre = "General";

            boolean existia = libroRepository.existsByTituloIgnoreCase(titulo);
            crear(new LibroEntity(titulo, subtitulo, isbn, anio), autores, categoriaNombre);
            if (!existia) guardados++;
        }
        return guardados;
    }

    private String safeString(Object o) {
        return o == null ? null : String.valueOf(o);
    }
}

