package src.main.java.com.aluracursos.screenmatch;

import com.aluracursos.screenmatch.service.LibroService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Scanner;


@SpringBootApplication
public class Application implements CommandLineRunner {

    @Autowired
    private LibroService libroService;

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }

    @Override
    public void run(String... args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== MENÚ LIBROS (Gutendex + PostgreSQL) ===");
            System.out.println("1) Listar libros");
            System.out.println("2) Buscar por título");
            System.out.println("3) Agregar manualmente");
            System.out.println("4) Eliminar por ID");
            System.out.println("5) Actualizar desde Gutendex");
            System.out.println("6) Salir");
            System.out.print("Opción: ");

            String op = sc.nextLine().trim();
            try {
                switch (op) {
                    case "1" -> libroService.listar().forEach(System.out::println);
                    case "2" -> {
                        System.out.print("Título a buscar: ");
                        String t = sc.nextLine();
                        libroService.buscarPorTitulo(t).forEach(System.out::println);
                    }
                    case "3" -> {
                        System.out.print("Título: ");
                        String titulo = sc.nextLine();
                        System.out.print("Subtítulo: ");
                        String subtitulo = sc.nextLine();
                        System.out.print("ISBN: ");
                        String isbn = sc.nextLine();
                        System.out.print("Año (opcional, Enter para null): ");
                        String anioStr = sc.nextLine();
                        Integer anio = anioStr.isBlank() ? null : Integer.parseInt(anioStr);
                        System.out.print("Autores (separados por coma): ");
                        String autores = sc.nextLine();
                        System.out.print("Categoría: ");
                        String categoria = sc.nextLine();
                        libroService.agregarManual(titulo, subtitulo, isbn, anio, autores, categoria);
                        System.out.println("Guardado.");
                    }
                    case "4" -> {
                        System.out.print("ID a eliminar: ");
                        Long id = Long.parseLong(sc.nextLine());
                        libroService.eliminar(id);
                        System.out.println("Eliminado (si existía).");
                    }
                    case "5" -> {
                        System.out.print("Buscar en Gutendex (Enter para popular por defecto): ");
                        String q = sc.nextLine();
                        int guardados = libroService.actualizarDesdeGutendex(q.isBlank() ? null : q);
                        System.out.println("Actualización finalizada. Guardados: " + guardados);
                    }
                    case "6" -> {
                        System.out.println("Adiós.");
                        return;
                    }
                    default -> System.out.println("Opción no válida.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}


