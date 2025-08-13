package com.ejemplo.gutendex;

import com.aluracursos.screenmatch.service.LibroService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.util.Scanner;

@SpringBootApplication(scanBasePackages = {
        "com.ejemplo.gutendex",
        "com.aluracursos.screenmatch"
})
public class GutendexApiApplication implements CommandLineRunner {

    @Autowired
    private LibroService libroService;

    public static void main(String[] args) {
        SpringApplication.run(GutendexApiApplication.class, args);
    }

    @Override
    public void run(String... args) {
        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.println("\n=== MENÚ LIBROS ===");
            System.out.println("1) Listar libros");
            System.out.println("2) Buscar libro por título en BD");
            System.out.println("3) Actualizar desde Gutendex");
            System.out.println("4) Salir");
            System.out.print("Opción: ");

            String op = sc.nextLine().trim();
            switch (op) {
                case "1" -> libroService.listar().forEach(System.out::println);
                case "2" -> {
                    System.out.print("Título: ");
                    String titulo = sc.nextLine();
                    libroService.buscarPorTitulo(titulo).forEach(System.out::println);
                }
                case "3" -> {
                    System.out.print("Buscar en Gutendex (Enter para popular por defecto): ");
                    String q = sc.nextLine();
                    int guardados = libroService.actualizarDesdeGutendex(q.isBlank() ? null : q);
                    System.out.println("Se guardaron " + guardados + " libros nuevos.");
                }
                case "4" -> {
                    System.out.println("Saliendo...");
                    return;
                }
                default -> System.out.println("Opción inválida");
            }
        }
    }
}
