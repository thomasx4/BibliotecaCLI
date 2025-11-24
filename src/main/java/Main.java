import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;
import model.Libros;
import model.Autores;
import model.Prestamos;
import model.Socios;
import repository.LibrosRepository;
import repository.AutoresRepository;
import repository.PrestamosRepository;
import repository.SociosRepository;

public class Main {
    public static void main(String[] args) throws SQLException {
        Scanner scanner = new Scanner(System.in);
        LibrosRepository librosRepository = new LibrosRepository();
        AutoresRepository autoresRepository = new AutoresRepository();
        PrestamosRepository prestamosRepository = new PrestamosRepository();
        SociosRepository sociosRepository = new SociosRepository();

        int opcion;

        do {
            System.out.println("\n SISTEMA DE BIBLIOTECA ");
            System.out.println("1. Gestionar Autores");
            System.out.println("2. Gestionar Libros");
            System.out.println("3. Gestionar Socios");
            System.out.println("4. Gestionar Prestamos");
            System.out.println("0. Salir");
            System.out.print("Seleccione una opción: ");

            opcion = scanner.nextInt();
            scanner.nextLine();

            switch (opcion) {
                case 1:
                    gestionarAutores(scanner, autoresRepository);
                    break;

                case 2:
                    gestionarLibros(scanner, librosRepository);
                    break;

                case 3:
                    gestionarSocios(scanner, sociosRepository);
                    break;

                case 4:
                    gestionarPrestamos(scanner, prestamosRepository, librosRepository);
                    break;

                case 0:
                    System.out.println("Hasta pronto");
                    break;

                default:
                    System.out.println("Opcion no valida");
            }
        } while (opcion != 0);

        scanner.close();
    }

    private static void gestionarAutores(Scanner scanner, AutoresRepository autoresRepository) {
        int opcionAutor;

        do {
            System.out.println("\n GESTION DE AUTORES ");
            System.out.println("1. Insertar Autor");
            System.out.println("2. Listar Autores");
            System.out.println("3. Consultar Autor por ID");
            System.out.println("4. Editar Autor");
            System.out.println("5. Eliminar Autor");
            System.out.println("0. Volver al menú Principal");
            System.out.print("Seleccione una opción: ");

            opcionAutor = scanner.nextInt();
            scanner.nextLine();

            switch (opcionAutor) {
                case 1:
                    System.out.print("Ingrese el nombre del autor: ");
                    String nombre = scanner.nextLine();
                    System.out.print("Ingrese la nacionalidad del autor: ");
                    String nacionalidad = scanner.nextLine();

                    Autores autor = new Autores(nombre, nacionalidad);
                    autoresRepository.insertarAutores(autor);
                    break;

                case 2:
                    System.out.println("\n Lista de Autores");
                    List<Autores> autores = AutoresRepository.listarAutores();
                    for (Autores a : autores) {
                        System.out.println("ID : " + a.getId() +
                                " | Nombre: " + a.getNombre() +
                                " | Nacionalidad: " + a.getNacionalidad());
                    }
                    break;

                case 3:
                    System.out.print("Ingrese el ID del autor a consultar: ");
                    long idConsulta = scanner.nextLong();
                    scanner.nextLine();

                    autoresRepository.consultarAutoresId(idConsulta);
                    break;

                case 4:
                    System.out.print("Ingrese el ID del autor a editar: ");
                    long idEditar = scanner.nextLong();
                    scanner.nextLine();

                    System.out.println("Autor actual:");
                    autoresRepository.consultarAutoresId(idEditar);

                    System.out.print("Ingrese el nuevo nombre del autor: ");
                    String nuevoNombre = scanner.nextLine();
                    System.out.print("Ingrese la nueva nacionalidad del autor: ");
                    String nuevaNacionalidad = scanner.nextLine();

                    autoresRepository.editarAutorId(idEditar, nuevoNombre, nuevaNacionalidad);
                    break;

                case 5:
                    System.out.print("Ingrese el ID del autor a eliminar: ");
                    long idEliminar = scanner.nextLong();
                    scanner.nextLine();

                    System.out.println("Autor a eliminar:");
                    autoresRepository.consultarAutoresId(idEliminar);

                    System.out.print("¿Está seguro de que desea eliminar este autor? (s/n): ");
                    String confirmacion = scanner.nextLine();
                    if (confirmacion.equalsIgnoreCase("s")) {
                        autoresRepository.eliminarAutorId(idEliminar);
                    } else {
                        System.out.println("Eliminación cancelada.");
                    }
                    break;

                case 0:
                    System.out.println("Volviendo al menú principal...");
                    break;

                default:
                    System.out.println("Opción no válida. Intente nuevamente.");
                    break;
            }
        } while (opcionAutor != 0);
    }

    private static void gestionarLibros(Scanner scanner, LibrosRepository librosRepository) {
        int opcionLibro;

        do {
            System.out.println("\n GESTION DE LIBROS ");
            System.out.println("1. Insertar Libro");
            System.out.println("2. Listar Libros");
            System.out.println("3. Buscar Libro por Título");
            System.out.println("4. Editar Libro");
            System.out.println("5. Eliminar Libro");
            System.out.println("0. Volver al menú Principal");
            System.out.print("Seleccione una opción: ");

            opcionLibro = scanner.nextInt();
            scanner.nextLine();

            switch (opcionLibro) {
                case 1:
                    System.out.print("Ingrese el ISBN del libro: ");
                    long isbn = scanner.nextLong();
                    scanner.nextLine();

                    System.out.print("Ingrese el título del libro: ");
                    String titulo = scanner.nextLine();

                    System.out.print("Ingrese el ID del autor: ");
                    long autorId = scanner.nextLong();
                    scanner.nextLine();

                    System.out.print("Ingrese el año de publicación: ");
                    long añoPublicacion = scanner.nextLong();
                    scanner.nextLine();

                    System.out.print("Ingrese la cantidad total: ");
                    long cantidadTotal = scanner.nextLong();
                    scanner.nextLine();

                    System.out.print("Ingrese la cantidad disponible: ");
                    long cantidadDisponible = scanner.nextLong();
                    scanner.nextLine();

                    Libros libro = new Libros(isbn, titulo, autorId, añoPublicacion, cantidadTotal, cantidadDisponible);
                    librosRepository.insertarLibro(libro);
                    break;

                case 2:
                    System.out.println("\n Lista de Libros");
                    List<Libros> libros = librosRepository.listarLibros();
                    for (Libros l : libros) {
                        System.out.println("ISBN: " + l.getIsbn() +
                                " | Título: " + l.getTitulo() +
                                " | Autor ID: " + l.getAutor_id() +
                                " | Año: " + l.getAño_publicacion() +
                                " | Total: " + l.getCantidad_total() +
                                " | Disponible: " + l.getCantidad_disponible());
                    }
                    break;

                case 3:
                    System.out.print("Ingrese el título del libro a buscar: ");
                    String tituloBuscar = scanner.nextLine();
                    librosRepository.buscarTitulo(tituloBuscar);
                    break;

                case 4:
                    System.out.print("Ingrese el ISBN del libro a editar: ");
                    long isbnEditar = scanner.nextLong();
                    scanner.nextLine();

                    System.out.println("Editando libro con ISBN: " + isbnEditar);

                    System.out.print("Ingrese el nuevo título del libro: ");
                    String nuevoTitulo = scanner.nextLine();

                    System.out.print("Ingrese el nuevo ID del autor: ");
                    long nuevoAutorId = scanner.nextLong();
                    scanner.nextLine();

                    System.out.print("Ingrese el nuevo año de publicación: ");
                    long nuevoAñoPublicacion = scanner.nextLong();
                    scanner.nextLine();

                    System.out.print("Ingrese la nueva cantidad total: ");
                    long nuevaCantidadTotal = scanner.nextLong();
                    scanner.nextLine();

                    System.out.print("Ingrese la nueva cantidad disponible: ");
                    long nuevaCantidadDisponible = scanner.nextLong();
                    scanner.nextLine();

                    librosRepository.editarLibroPorIsbn(isbnEditar, nuevoTitulo, nuevoAutorId, nuevoAñoPublicacion, nuevaCantidadTotal, nuevaCantidadDisponible);
                    break;

                case 5:
                    System.out.print("Ingrese el ISBN del libro a eliminar: ");
                    long isbnEliminar = scanner.nextLong();
                    scanner.nextLine();

                    System.out.print("¿Está seguro de que desea eliminar este libro? (s/n): ");
                    String confirmacion = scanner.nextLine();
                    if (confirmacion.equalsIgnoreCase("s")) {
                        librosRepository.eliminarLibroPorIsbn(isbnEliminar);
                    } else {
                        System.out.println("Eliminación cancelada.");
                    }
                    break;

                case 0:
                    System.out.println("Volviendo al menú principal...");
                    break;

                default:
                    System.out.println("Opción no válida. Intente nuevamente.");
                    break;
            }
        } while (opcionLibro != 0);
    }

    private static void gestionarSocios(Scanner scanner, SociosRepository sociosRepository) {
        int opcionSocio;

        do {
            System.out.println("\n GESTION DE SOCIOS ");
            System.out.println("1. Insertar Socio");
            System.out.println("2. Listar Socios");
            System.out.println("3. Consultar Socio por ID");
            System.out.println("4. Consultar Socio por DNI");
            System.out.println("5. Editar Socio");
            System.out.println("6. Eliminar Socio");
            System.out.println("0. Volver al menú Principal");
            System.out.print("Seleccione una opción: ");

            opcionSocio = scanner.nextInt();
            scanner.nextLine();

            switch (opcionSocio) {
                case 1:
                    System.out.print("Ingrese el nombre del socio: ");
                    String nombre = scanner.nextLine();
                    System.out.print("Ingrese el apellido del socio: ");
                    String apellido = scanner.nextLine();
                    System.out.print("Ingrese el DNI del socio: ");
                    String dni = scanner.nextLine();
                    System.out.print("Ingrese el teléfono del socio: ");
                    String telefono = scanner.nextLine();

                    Socios socio = new Socios(nombre, apellido, dni, telefono);
                    sociosRepository.insertarSocio(socio);
                    break;

                case 2:
                    System.out.println("\n Lista de Socios");
                    List<Socios> socios = sociosRepository.listarSocios();
                    for (Socios s : socios) {
                        System.out.println("ID: " + s.getId() +
                                " | Nombre: " + s.getNombre() +
                                " | Apellido: " + s.getApellido() +
                                " | DNI: " + s.getDni() +
                                " | Teléfono: " + s.getTelefono());
                    }
                    break;

                case 3:
                    System.out.print("Ingrese el ID del socio a consultar: ");
                    long idConsulta = scanner.nextLong();
                    scanner.nextLine();
                    sociosRepository.consultarSocioPorId(idConsulta);
                    break;

                case 4:
                    System.out.print("Ingrese el DNI del socio a consultar: ");
                    String dniConsulta = scanner.nextLine();
                    sociosRepository.consultarSocioPorDni(dniConsulta);
                    break;

                case 5:
                    System.out.print("Ingrese el ID del socio a editar: ");
                    long idEditar = scanner.nextLong();
                    scanner.nextLine();

                    System.out.println("Socio actual:");
                    sociosRepository.consultarSocioPorId(idEditar);

                    System.out.print("Ingrese el nuevo nombre del socio: ");
                    String nuevoNombre = scanner.nextLine();
                    System.out.print("Ingrese el nuevo apellido del socio: ");
                    String nuevoApellido = scanner.nextLine();
                    System.out.print("Ingrese el nuevo DNI del socio: ");
                    String nuevoDni = scanner.nextLine();
                    System.out.print("Ingrese el nuevo teléfono del socio: ");
                    String nuevoTelefono = scanner.nextLine();

                    sociosRepository.editarSocioPorId(idEditar, nuevoNombre, nuevoApellido, nuevoDni, nuevoTelefono);
                    break;

                case 6:
                    System.out.print("Ingrese el ID del socio a eliminar: ");
                    long idEliminar = scanner.nextLong();
                    scanner.nextLine();

                    System.out.println("Socio a eliminar:");
                    sociosRepository.consultarSocioPorId(idEliminar);

                    System.out.print("¿Está seguro de que desea eliminar este socio? (s/n): ");
                    String confirmacion = scanner.nextLine();
                    if (confirmacion.equalsIgnoreCase("s")) {
                        sociosRepository.eliminarSocioPorId(idEliminar);
                    } else {
                        System.out.println("Eliminación cancelada.");
                    }
                    break;

                case 0:
                    System.out.println("Volviendo al menú principal...");
                    break;

                default:
                    System.out.println("Opción no válida. Intente nuevamente.");
                    break;
            }
        } while (opcionSocio != 0);
    }

    private static void gestionarPrestamos(Scanner scanner, PrestamosRepository prestamosRepository, LibrosRepository librosRepository) {
        int opcionPrestamo;

        do {
            System.out.println("\n GESTION DE PRESTAMOS ");
            System.out.println("1. Realizar préstamo");
            System.out.println("2. Devolver libro");
            System.out.println("3. Listar préstamos activos");
            System.out.println("4. Listar préstamos por socio");
            System.out.println("5. Ver libros prestados y socios");
            System.out.println("0. Volver al menú Principal");
            System.out.print("Seleccione una opción: ");

            opcionPrestamo = scanner.nextInt();
            scanner.nextLine();

            switch (opcionPrestamo) {
                case 1:
                    System.out.print("Ingrese el ISBN del libro: ");
                    String isbn = scanner.nextLine();

                    System.out.print("Ingrese el ID del socio: ");
                    int socioId = scanner.nextInt();
                    scanner.nextLine();

                    Prestamos prestamo = getPrestamo(isbn, socioId);
                    boolean prestamoExitoso = prestamosRepository.realizarPrestamo(prestamo);

                    if (prestamoExitoso) {
                        System.out.println("Préstamo realizado exitosamente");
                    } else {
                        System.out.println("Error al realizar el préstamo. Verifique la disponibilidad del libro.");
                    }
                    break;

                case 2:
                    System.out.print("Ingrese el ID del préstamo a devolver: ");
                    int idPrestamo = scanner.nextInt();
                    scanner.nextLine();

                    System.out.print("¿Está seguro de que desea devolver este libro? (s/n): ");
                    String confirmacion = scanner.nextLine();
                    if (confirmacion.equalsIgnoreCase("s")) {
                        boolean devolucionExitosa = prestamosRepository.devolverLibro(idPrestamo);
                        if (devolucionExitosa) {
                            System.out.println("Libro devuelto exitosamente");
                        } else {
                            System.out.println("Error al devolver el libro. Verifique el ID del préstamo.");
                        }
                    } else {
                        System.out.println("Devolución cancelada.");
                    }
                    break;

                case 3:
                    System.out.println("\n Lista de Préstamos Activos");
                    List<Prestamos> prestamosActivos = prestamosRepository.listarPrestamosActivos();
                    if (prestamosActivos.isEmpty()) {
                        System.out.println("No hay préstamos activos");
                    }
                    break;

                case 4:
                    System.out.print("Ingrese el ID del socio: ");
                    int idSocio = scanner.nextInt();
                    scanner.nextLine();

                    prestamosRepository.listarPrestamosPorSocio(idSocio);
                    break;

                case 5:
                    prestamosRepository.listarLibrosPrestadosConSocios();
                    break;

                case 0:
                    System.out.println("Volviendo al menú principal...");
                    break;

                default:
                    System.out.println("Opción no válida. Intente nuevamente.");
                    break;
            }
        } while (opcionPrestamo != 0);
    }

    private static Prestamos getPrestamo(String isbn, int socioId) {
        java.util.Date fechaPrestamo = new java.util.Date();

        java.util.Calendar calendario = java.util.Calendar.getInstance();
        calendario.setTime(fechaPrestamo);
        calendario.add(java.util.Calendar.DAY_OF_YEAR, 15);
        java.util.Date fechaDevolucionPrevista = calendario.getTime();

        Prestamos prestamo = new Prestamos(isbn, socioId, fechaPrestamo, fechaDevolucionPrevista, "PRESTADO");
        return prestamo;
    }
}