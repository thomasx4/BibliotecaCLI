package repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import db.Conexion;
import model.Socios;

public class SociosRepository {

    public void insertarSocio(Socios socio) {
        String sql = "INSERT INTO SOCIOS (NOMBRE, APELLIDO, DNI, TELEFONO) VALUES (?, ?, ?, ?)";

        try (Connection connection = Conexion.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);

            preparedStatement.setString(1, socio.getNombre());
            preparedStatement.setString(2, socio.getApellido());
            preparedStatement.setString(3, socio.getDni());
            preparedStatement.setString(4, socio.getTelefono());

            preparedStatement.executeUpdate();
            System.out.println("Socio insertado correctamente");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<Socios> listarSocios() {
        String sql = "SELECT * FROM SOCIOS";
        List<Socios> socios = new ArrayList<>();

        try (Connection connection = Conexion.getConnection()) {
            Statement statement = connection.createStatement();
            ResultSet resultSet = statement.executeQuery(sql);

            while (resultSet.next()) {
                socios.add(new Socios(
                        resultSet.getLong("ID"),
                        resultSet.getString("NOMBRE"),
                        resultSet.getString("APELLIDO"),
                        resultSet.getString("DNI"),
                        resultSet.getString("TELEFONO")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return socios;
    }

    public Socios consultarSocioPorId(Long id) {
        String sql = "SELECT * FROM SOCIOS WHERE ID = ?";
        Socios socio = null;

        try (Connection connection = Conexion.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setLong(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                socio = new Socios(
                        resultSet.getLong("ID"),
                        resultSet.getString("NOMBRE"),
                        resultSet.getString("APELLIDO"),
                        resultSet.getString("DNI"),
                        resultSet.getString("TELEFONO")
                );
                System.out.println("Socio encontrado: " + socio.getNombre() + " " + socio.getApellido());
                System.out.println("DNI: " + socio.getDni());
                System.out.println("Teléfono: " + socio.getTelefono());
            } else {
                System.out.println("Socio no encontrado con ID: " + id);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return socio;
    }

    public Socios consultarSocioPorDni(String dni) {
        String sql = "SELECT * FROM SOCIOS WHERE DNI = ?";
        Socios socio = null;

        try (Connection connection = Conexion.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, dni);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                socio = new Socios(
                        resultSet.getLong("ID"),
                        resultSet.getString("NOMBRE"),
                        resultSet.getString("APELLIDO"),
                        resultSet.getString("DNI"),
                        resultSet.getString("TELEFONO")
                );
                System.out.println("Socio encontrado: " + socio.getNombre() + " " + socio.getApellido());
            } else {
                System.out.println("Socio no encontrado con DNI: " + dni);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return socio;
    }

    public void eliminarSocioPorId(Long id) {
        String sql = "DELETE FROM SOCIOS WHERE ID = ?";
        try (Connection connection = Conexion.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setLong(1, id);
            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Socio eliminado correctamente con ID: " + id);
            } else {
                System.out.println("No se encontró ningún socio con ID: " + id);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void editarSocioPorId(Long id, String nuevoNombre, String nuevoApellido, String nuevoDni, String nuevoTelefono) {
        String sql = "UPDATE SOCIOS SET NOMBRE = ?, APELLIDO = ?, DNI = ?, TELEFONO = ? WHERE ID = ?";
        try (Connection connection = Conexion.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, nuevoNombre);
            preparedStatement.setString(2, nuevoApellido);
            preparedStatement.setString(3, nuevoDni);
            preparedStatement.setString(4, nuevoTelefono);
            preparedStatement.setLong(5, id);

            int rowsAffected = preparedStatement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Socio actualizado correctamente con ID: " + id);
            } else {
                System.out.println("No se encontró ningún socio con ID: " + id);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean existeSocio(Long id) {
        String sql = "SELECT COUNT(*) as count FROM SOCIOS WHERE ID = ?";
        try (Connection connection = Conexion.getConnection()) {
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setLong(1, id);
            ResultSet resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                return resultSet.getInt("count") > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
}