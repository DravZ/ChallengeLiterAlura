package com.dravz.literatura.principal;

import com.dravz.literatura.model.*;
import com.dravz.literatura.repository.IAutorRepository;
import com.dravz.literatura.repository.ILibroRepository;
import com.dravz.literatura.service.ConsumoAPI;
import com.dravz.literatura.service.ConversorDatos;

import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    private ILibroRepository libroRepository;
    private IAutorRepository autorRepository;

    private  String URL_BASE = "https://gutendex.com/books/";
    private ConsumoAPI consumoApi = new ConsumoAPI();
    private Scanner sc = new Scanner(System.in);
    private ConversorDatos conversor = new ConversorDatos();

    public Main() {

    }

    public Main(ILibroRepository libroRepository, IAutorRepository autorRepository) {
        this.libroRepository = libroRepository;
        this.autorRepository = autorRepository;
    }

    public void showMenu() {
        var opcion = -1;
        while(opcion != 0){
            var menu = """
                    1 - Buscar libro por titulo
                    2 - Buscar libros registrados
                    3 - Listar autores registrados
                    4 - Listar autores vivos en un determinado año
                    5 - Listar libros por idioma
                    
                    0 - Salir
                    """;

            System.out.printf(menu);
            opcion = sc.nextInt();
            sc.nextLine();

            switch (opcion){
                case 0:
                    System.out.println("Gracias por usar!");
                    break;
                case 1:
                    buscarLibro();
                    break;
                case 2:
                    mostrarLibrosRegistrados();
                    break;
                case 3:
                    mostrarAutoresRegistrados();
                    break;
                case 4:
                    mostrarAutoresVivosEnAnio();
                    break;
                case 5:
                    mostrarLibrosPorIdioma();
                    break;
                default:
                    System.out.println("Opcion invalida.");
                    break;
            }
        }
    }

    private void mostrarLibrosPorIdioma() {
        System.out.println("""
                Ingrese el idioma para buscar los libros:
                es - español
                en - inglés
                fr - francés
                pt - portugues
                """);
        String idioma = sc.nextLine();

        Optional<List<Libro>> libros = libroRepository.finLibrosPorIdioma(idioma);
        if(libros.isPresent() && !libros.get().isEmpty()){
            libros.get().forEach(l -> {
                System.out.printf("""
                        ----LIBRO----
                        Titulo: %s
                        Autor: %s
                        Idioma: %s
                        Numero de descargas: %.2f
                        -------------
                        """, l.getTitulo(), l.getAutor().getNombre(), l.getIdioma(), l.getNumDescargas());
            });

        }else{
            System.out.println("No se encontraron libros en ese idioma.");
        }
    }

    private void mostrarAutoresVivosEnAnio() {
        System.out.println("Ingrese el año del que desea buscar autores vivos: ");
        Integer anio = sc.nextInt();
        sc.nextLine();

        List<Autor> autoresVivos = autorRepository.findAutoresVivosHastaAnio(anio);
        autoresVivos.forEach(System.out::println);
    }

    private void mostrarAutoresRegistrados() {
        List<Autor> autoresRegistrados = autorRepository.findAll();
        autoresRegistrados.forEach(System.out::println);
    }

    private void mostrarLibrosRegistrados() {
        List<Libro> librosRegistrados = libroRepository.findAll();
        librosRegistrados.forEach(l -> {
            System.out.printf("""
                        ----LIBRO----
                        Titulo: %s
                        Autor: %s
                        Idioma: %s
                        Numero de descargas: %.2f
                        -------------
                        """, l.getTitulo(), l.getAutor().getNombre(), l.getIdioma(), l.getNumDescargas());
        });
    }

    private void buscarLibro() {
        System.out.println("Escribe el nombre del libro que deseas buscar: ");
        var nombreLibro = sc.nextLine();
        var json = consumoApi.obtenerDatos(URL_BASE + "?search=" + nombreLibro.replace(" ","+"));
        //System.out.println(json);
        var res = conversor.obtenerDatos(json, Datos.class);

        Optional<DatosLibros> libroBuscado = res.libros().stream()
                .filter(l -> l.titulo().toUpperCase().contains(nombreLibro.toUpperCase()))
                .findFirst();

        if(libroBuscado.isPresent()){
            //System.out.println("Resultado: " );

            //System.out.println(libroBuscado.get());
            Optional<DatosAutor> datosAutor = libroBuscado.get().autor().stream().findFirst();

            Autor autor = null;
            if(datosAutor.isPresent()){
                Optional<Autor> optionalAutor = autorRepository.findByNombre(datosAutor.get().nombre());
                if(optionalAutor.isPresent()){
                    //System.out.println(optionalAutor.get());
                    autor = optionalAutor.get();
                }else{
                    //System.out.println("No estaba registrado el autor, registrando...");
                    autor = new Autor(datosAutor.get());
                    autorRepository.save(autor);
                }

                Libro libro = null;

                Optional<Libro> libroOptional = libroRepository.findByTitulo(libroBuscado.get().titulo());
                if(libroOptional.isEmpty()){
                    libro = new Libro(libroBuscado.get());
                    libro.setAutor(autor);
                    libroRepository.save(libro);
                }else{
                    libro = libroOptional.get();
                }
                System.out.printf("""
                        ----LIBRO----
                        Titulo: %s
                        Autor: %s
                        Idioma: %s
                        Numero de descargas: %.2f
                        -------------
                        """, libro.getTitulo(), libro.getAutor().getNombre(), libro.getIdioma(), libro.getNumDescargas());

            }


        }else {
            System.out.println("No se encontro el libro");
        }
        //DatosSerie datos = conversor.obtenerDatos(json, DatosSerie.class);
        //return datos;
    }
}
