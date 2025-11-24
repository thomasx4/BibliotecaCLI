package repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import db.Conexion;
import model.Libros;

public class LibrosRepository {

    public void insertarLibro(Libros libro) {
        String sql = "INSERT INTO LIBROS (ISBN, TITULO, AUTOR_ID, AÑO_PUBLICACION, CANTIDAD_TOTAL, CANTIDAD_DISPONIBLE) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = Conexion.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setLong(1, libro.getIsbn());
            preparedStatement.setString(2, libro.getTitulo());
            preparedStatement.setLong(3, libro.getAutor_id());
            preparedStatement.setLong(4, libro.getAño_publicacion());
            preparedStatement.setLong(5, libro.getCantidad_total());
            preparedStatement.setLong(6, libro.getCantidad_disponible());

            preparedStatement.executeUpdate();
            System.out.println("Libro insertado correctamente");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Libros> listarLibros() {
        String sql = "SELECT * FROM LIBROS";
        List<Libros> libros = new ArrayList<>();

        try (Connection connection = Conexion.getConnection()) {
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(sql);

            while (resultSet.next()) {
                libros.add(new Libros(
                        resultSet.getLong("ISBN"),
                        resultSet.getString("TITULO"),
                        resultSet.getLong("AUTOR_ID"),
                        resultSet.getLong("AÑO_PUBLICACION"),
                        resultSet.getLong("CANTIDAD_TOTAL"),
                        resultSet.getLong("CANTIDAD_DISPONIBLE")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return libros;
    }

    public Libros buscarTitulo(String titulo) {
        String sql = "SELECT * FROM LIBROS WHERE TITULO = ?";
        Libros libro = null;

        try (Connection connection = Conexion.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, titulo);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                libro = new Libros(
                        resultSet.getLong("ISBN"),
                        resultSet.getString("TITULO"),
                        resultSet.getLong("AUTOR_ID"),
                        resultSet.getLong("AÑO_PUBLICACION"),
                        resultSet.getLong("CANTIDAD_TOTAL"),
                        resultSet.getLong("CANTIDAD_DISPONIBLE")
                );
                System.out.println("Libro encontrado: " + libro.getTitulo());
                System.out.println("ISBN: " + libro.getIsbn());
                System.out.println("Autor ID: " + libro.getAutor_id());
                System.out.println("Año Publicacion: " + libro.getAño_publicacion());
                System.out.println("Cantidad Total: " + libro.getCantidad_total());
                System.out.println("Cantidad Disponible: " + libro.getCantidad_disponible());
            } else {
                // Fixed: Corrected typo in println
                System.out.println("Libro no encontrado con ese Titulo: " + titulo);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return libro;
    }

    public void eliminarLibroPorIsbn(Long isbn) {
        String sql = "DELETE FROM LIBROS WHERE ISBN = ?";
        try (Connection connection = Conexion.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setLong(1, isbn);
            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Libro eliminado correctamente por ISBN: " + isbn);
            } else {
                // Fixed: Corrected typo in println
                System.out.println("No se encontró ningun libro con ISBN: " + isbn);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void editarLibroPorIsbn(Long isbn, String nuevoTitulo, Long nuevoAutor_id, Long nuevoAño_publicacion, Long nuevoCantidad_total, Long nuevoCantidad_disponible) {
        String sql = "UPDATE LIBROS SET TITULO = ?, AUTOR_ID = ?, AÑO_PUBLICACION = ?, CANTIDAD_TOTAL = ?, CANTIDAD_DISPONIBLE = ? WHERE ISBN = ?";
        try (Connection connection = Conexion.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, nuevoTitulo);
            preparedStatement.setLong(2, nuevoAutor_id);
            preparedStatement.setLong(3, nuevoAño_publicacion);
            preparedStatement.setLong(4, nuevoCantidad_total);
            preparedStatement.setLong(5, nuevoCantidad_disponible);
            preparedStatement.setLong(6, isbn);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Libro actualizado correctamente con ISBN: " + isbn);
            } else {
                System.out.println("No se encontro ningun libro con ISBN: " + isbn);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}