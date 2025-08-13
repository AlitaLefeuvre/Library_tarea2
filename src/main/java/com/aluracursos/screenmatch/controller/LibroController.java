package src.main.java.com.aluracursos.screenmatch.controller;

import com.aluracursos.screenmatch.entity.LibroEntity;
import com.aluracursos.screenmatch.service.LibroService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/api/libros")
public class LibroController {

    private final LibroService libroService;

    public LibroController(LibroService libroService) {
        this.libroService = libroService;
    }


    @GetMapping
    public List<LibroEntity> listar() {
        return libroService.listar();
    }

    @GetMapping("/{id}")
    public ResponseEntity<LibroEntity> obtener(@PathVariable Long id) {
        return libroService.obtener(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


    @PostMapping
    public ResponseEntity<LibroEntity> crear(@RequestBody Map<String, Object> body) {
        String titulo = (String) body.get("titulo");
        if (titulo == null || titulo.isBlank()) {
            return ResponseEntity.badRequest().build();
        }
        String subtitulo = (String) body.getOrDefault("subtitulo", null);
        String isbn = (String) body.getOrDefault("isbn", null);
        Integer anio = body.get("anio") == null ? null : (Integer) body.get("anio");

        Set<String> autores = toSet((String) body.get("autores")); // CSV
        String categoria = (String) body.getOrDefault("categoria", null);

        LibroEntity creado = libroService.crear(new LibroEntity(titulo, subtitulo, isbn, anio), autores, categoria);
        return ResponseEntity.ok(creado);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LibroEntity> actualizar(@PathVariable Long id, @RequestBody Map<String, Object> body) {
        LibroEntity data = new LibroEntity(
                (String) body.getOrDefault("titulo", null),
                (String) body.getOrDefault("subtitulo", null),
                (String) body.getOrDefault("isbn", null),
                body.get("anio") == null ? null : (Integer) body.get("anio"));

        Set<String> autores = null;
        if (body.containsKey("autores")) autores = toSet((String) body.get("autores"));
        String categoria = body.containsKey("categoria") ? (String) body.get("categoria") : null;

        LibroEntity actualizado = libroService.actualizar(id, data, autores, categoria);
        return ResponseEntity.ok(actualizado);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        libroService.eliminar(id);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/search")
    public List<LibroEntity> buscarPorTitulo(@RequestParam  String titulo) {
        return libroService.buscarPorTitulo(titulo);
    }

    @PostMapping("/actualizar")
    public Map<String, Object> actualizarDesdeApi(@RequestParam(required = false) String q) {
        int guardados = libroService.actualizarDesdeGutendex(q);
        return Map.of("guardados", guardados);
    }


    @GetMapping("/menu")
    public String menu() {
        return """
                <html>
                  <body>
                    <h2>API Libros - Menu rápido</h2>
                    <ul>
                      <li>GET <a href="/api/libros">/api/libros</a></li>
                      <li>GET /api/libros/{id}</li>
                      <li>GET <a href="/api/libros/search?titulo=emma">/api/libros/search?titulo=emma</a></li>
                      <li>POST /api/libros (JSON: titulo, subtitulo, isbn, anio, autores, categoria)</li>
                      <li>PUT /api/libros/{id}</li>
                      <li>DELETE /api/libros/{id}</li>
                      <li>POST <a href="/api/libros/actualizar">/api/libros/actualizar</a> (?q=palabra)</li>
                    </ul>
                  </body>
                </html>
                """;
    }

    private Set<String> toSet(String csv) {
        if (csv == null || csv.isBlank()) return new HashSet<>();
        Set<String> s = new HashSet<>();
        for (String p : csv.split(",")) if (!p.isBlank()) s.add(p.trim());
        return s;
    }
}


