package repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import db.Conexion;
import model.Autores;

public class AutoresRepository {
    public void insertarAutores(Autores autor) {
        String sql = "INSERT INTO AUTORES (NOMBRE, NACIONALIDAD) VALUES (?, ?)";

        try (Connection connection = Conexion.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);

            preparedStatement.setString(1, autor.getNombre());
            preparedStatement.setString(2, autor.getNacionalidad());

            preparedStatement.executeUpdate();

            System.out.println("Autor insertado correctamente");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static List<Autores> listarAutores() {
        String sql = "SELECT * FROM AUTORES";
        List<Autores> autores = new ArrayList<>();

        try (Connection connection = Conexion.getConnection()) {
            Statement statement = connection.createStatement();
            ResultSet resultSet = ((java.sql.Statement) statement).executeQuery(sql);

            while (resultSet.next()) {
                autores.add(new Autores(
                        resultSet.getLong("ID"),
                        resultSet.getString("NOMBRE"),
                        resultSet.getString("NACIONALIDAD")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return autores;
    }

    public void consultarAutoresId(Long id) {
        String sql = "SELECT * FROM AUTORES WHERE ID = ?";
        try (Connection connection = Conexion.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setLong(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                Autores autor = new Autores(
                        resultSet.getLong("ID"),
                        resultSet.getString("NOMBRE"),
                        resultSet.getString("NACIONALIDAD")
                );
                System.out.println("autor encontrado: " + autor.getNombre());
                System.out.println("Nacionalidad: " + autor.getNacionalidad());
                System.out.println("ID: " + autor.getId());
            } else {
                System.out.println("autor no encontrado con ID: " + id);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void eliminarAutorId(Long id) {
        String sql = "DELETE FROM AUTORES WHERE ID = ?";
        try (Connection connection = Conexion.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setLong(1, id);
            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Actor eliminado correctamente con ID: " + id);
            } else {
                System.out.println("No se encontro ningun actor con ID: " + id);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void editarAutorId(Long id, String nuevoNombre, String nuevaNacionalidad) {
        String sql = "UPDATE AUTORES SET NOMBRE = ?, NACIONALIDAD = ? WHERE ID = ?";
        try (Connection connection = Conexion.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, nuevoNombre);
            preparedStatement.setString(2, nuevaNacionalidad);
            preparedStatement.setLong(3, id);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Actor actualizado correctamente con ID: " + id);
            } else {
                System.out.println("No se encontro ningun actor con ID: " + id);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}