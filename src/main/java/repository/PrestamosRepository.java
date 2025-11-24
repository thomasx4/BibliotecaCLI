package repository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import db.Conexion;
import model.Prestamos;

public class PrestamosRepository {

    public boolean realizarPrestamo(Prestamos prestamo) {
        Connection connection = null;
        try {
            connection = Conexion.getConnection();
            connection.setAutoCommit(false); // Iniciar transacción

            if (!verificarDisponibilidadLibro(connection, prestamo.getLibroIsbn())) {
                System.out.println("El libro no está disponible para préstamo");
                return false;
            }

            if (!verificarSocioExiste(connection, prestamo.getSocioId())) {
                System.out.println("El socio no existe");
                return false;
            }

            String sqlPrestamo = "INSERT INTO prestamos (libro_isbn, socio_id, fecha_prestamo, fecha_devolucion_prevista, estado) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmtPrestamo = connection.prepareStatement(sqlPrestamo);
            stmtPrestamo.setString(1, prestamo.getLibroIsbn());
            stmtPrestamo.setInt(2, prestamo.getSocioId());
            stmtPrestamo.setDate(3, new java.sql.Date(prestamo.getFechaPrestamo().getTime()));
            stmtPrestamo.setDate(4, new java.sql.Date(prestamo.getFechaDevolucionPrevista().getTime()));
            stmtPrestamo.setString(5, "PRESTADO");
            stmtPrestamo.executeUpdate();

            String sqlActualizarLibro = "UPDATE libros SET cantidad_disponible = cantidad_disponible - 1 WHERE isbn = ?";
            PreparedStatement stmtLibro = connection.prepareStatement(sqlActualizarLibro);
            stmtLibro.setString(1, prestamo.getLibroIsbn());
            stmtLibro.executeUpdate();

            connection.commit();
            System.out.println("Préstamo realizado exitosamente");
            return true;

        } catch (SQLException e) {
            try {
                if (connection != null) connection.rollback(); // Revertir en caso de error
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error al realizar préstamo: " + e.getMessage());
            return false;
        } finally {
            try {
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private boolean verificarDisponibilidadLibro(Connection connection, String isbn) throws SQLException {
        String sql = "SELECT cantidad_disponible FROM libros WHERE isbn = ?";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setString(1, isbn);
        ResultSet rs = stmt.executeQuery();

        if (rs.next()) {
            int cantidadDisponible = rs.getInt("cantidad_disponible");
            return cantidadDisponible > 0;
        }
        return false;
    }

    private boolean verificarSocioExiste(Connection connection, Integer socioId) throws SQLException {
        String sql = "SELECT id FROM socios WHERE id = ?";
        PreparedStatement stmt = connection.prepareStatement(sql);
        stmt.setInt(1, socioId);
        ResultSet rs = stmt.executeQuery();
        return rs.next();
    }

    public boolean devolverLibro(int prestamoId) {
        Connection connection = null;
        try {
            connection = Conexion.getConnection();
            connection.setAutoCommit(false);

            String sqlGetPrestamo = "SELECT libro_isbn FROM prestamos WHERE id = ? AND estado = 'PRESTADO'";
            PreparedStatement stmtGet = connection.prepareStatement(sqlGetPrestamo);
            stmtGet.setInt(1, prestamoId);
            ResultSet rs = stmtGet.executeQuery();

            if (!rs.next()) {
                System.out.println("Préstamo no encontrado o ya devuelto");
                return false;
            }

            String libroIsbn = rs.getString("libro_isbn");

            String sqlUpdatePrestamo = "UPDATE prestamos SET estado = 'DEVUELTO', fecha_devolucion_real = CURDATE() WHERE id = ?";
            PreparedStatement stmtUpdate = connection.prepareStatement(sqlUpdatePrestamo);
            stmtUpdate.setInt(1, prestamoId);
            int filasActualizadas = stmtUpdate.executeUpdate();

            if (filasActualizadas == 0) {
                System.out.println("No se pudo actualizar el préstamo");
                return false;
            }

            String sqlUpdateLibro = "UPDATE libros SET cantidad_disponible = cantidad_disponible + 1 WHERE isbn = ?";
            PreparedStatement stmtLibro = connection.prepareStatement(sqlUpdateLibro);
            stmtLibro.setString(1, libroIsbn);
            stmtLibro.executeUpdate();

            connection.commit();
            System.out.println("Libro devuelto exitosamente");
            return true;

        } catch (SQLException e) {
            try {
                if (connection != null) connection.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.err.println("Error al devolver libro: " + e.getMessage());
            return false;
        } finally {
            try {
                if (connection != null) connection.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    public List<Prestamos> listarPrestamosActivos() {
        String sql = "SELECT p.*, l.titulo, s.nombre as socio_nombre " +
                "FROM prestamos p " +
                "JOIN libros l ON p.libro_isbn = l.isbn " +
                "JOIN socios s ON p.socio_id = s.id " +
                "WHERE p.estado = 'PRESTADO' " +
                "ORDER BY p.fecha_devolucion_prevista";
        List<Prestamos> prestamos = new ArrayList<>();

        try (Connection connection = Conexion.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("\n=== PRÉSTAMOS ACTIVOS ===");
            while (rs.next()) {
                Prestamos prestamo = new Prestamos(
                        rs.getInt("id"),
                        rs.getString("libro_isbn"),
                        rs.getInt("socio_id"),
                        rs.getDate("fecha_prestamo"),
                        rs.getDate("fecha_devolucion_prevista"),
                        rs.getDate("fecha_devolucion_real"),
                        rs.getString("estado")
                );
                prestamos.add(prestamo);

                System.out.println("ID Préstamo: " + rs.getInt("id") +
                        " | Libro: " + rs.getString("titulo") +
                        " | Socio: " + rs.getString("socio_nombre") +
                        " | Fecha Préstamo: " + rs.getDate("fecha_prestamo") +
                        " | Devolución: " + rs.getDate("fecha_devolucion_prevista"));
            }

            if (prestamos.isEmpty()) {
                System.out.println("No hay préstamos activos");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al listar préstamos activos: " + e.getMessage());
        }
        return prestamos;
    }

    public void listarPrestamosPorSocio(int socioId) {
        String sql = "SELECT p.*, l.titulo, s.nombre as socio_nombre " +
                "FROM prestamos p " +
                "JOIN libros l ON p.libro_isbn = l.isbn " +
                "JOIN socios s ON p.socio_id = s.id " +
                "WHERE p.socio_id = ? " +
                "ORDER BY p.fecha_prestamo DESC";

        try (Connection connection = Conexion.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, socioId);
            ResultSet rs = stmt.executeQuery();

            System.out.println("\n=== PRÉSTAMOS DEL SOCIO ID: " + socioId + " ===");
            boolean tienePrestamos = false;

            while (rs.next()) {
                tienePrestamos = true;
                System.out.println("ID Préstamo: " + rs.getInt("id") +
                        " | Libro: " + rs.getString("titulo") +
                        " | ISBN: " + rs.getString("libro_isbn") +
                        " | Fecha Préstamo: " + rs.getDate("fecha_prestamo") +
                        " | Devolución Prevista: " + rs.getDate("fecha_devolucion_prevista") +
                        " | Estado: " + rs.getString("estado") +
                        (rs.getDate("fecha_devolucion_real") != null ?
                                " | Devolución Real: " + rs.getDate("fecha_devolucion_real") : ""));
            }

            if (!tienePrestamos) {
                System.out.println("El socio no tiene préstamos registrados");
            }

        } catch (SQLException e) {
            System.err.println("❌ Error al listar préstamos del socio: " + e.getMessage());
        }
    }

    public void listarLibrosPrestadosConSocios() {
        String sql = "SELECT p.id as prestamo_id, l.isbn, l.titulo, s.id as socio_id, s.nombre as socio_nombre, " +
                "p.fecha_prestamo, p.fecha_devolucion_prevista " +
                "FROM prestamos p " +
                "JOIN libros l ON p.libro_isbn = l.isbn " +
                "JOIN socios s ON p.socio_id = s.id " +
                "WHERE p.estado = 'PRESTADO' " +
                "ORDER BY s.nombre, l.titulo";

        try (Connection connection = Conexion.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("\n=== LIBROS PRESTADOS ACTUALMENTE ===");
            boolean hayLibrosPrestados = false;

            while (rs.next()) {
                hayLibrosPrestados = true;
                System.out.println("Libro: " + rs.getString("titulo") +
                        " | ISBN: " + rs.getString("isbn") +
                        " | Socio: " + rs.getString("socio_nombre") +
                        " (ID: " + rs.getInt("socio_id") + ")" +
                        " | Préstamo: " + rs.getDate("fecha_prestamo") +
                        " | Devolución: " + rs.getDate("fecha_devolucion_prevista"));
            }

            if (!hayLibrosPrestados) {
                System.out.println("No hay libros prestados actualmente");
            }

        } catch (SQLException e) {
            System.err.println("Error al listar libros prestados: " + e.getMessage());
        }
    }

    public Prestamos obtenerPrestamoPorId(int id) {
        String sql = "SELECT * FROM prestamos WHERE id = ?";
        try (Connection connection = Conexion.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return new Prestamos(
                        rs.getInt("id"),
                        rs.getString("libro_isbn"),
                        rs.getInt("socio_id"),
                        rs.getDate("fecha_prestamo"),
                        rs.getDate("fecha_devolucion_prevista"),
                        rs.getDate("fecha_devolucion_real"),
                        rs.getString("estado")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener préstamo: " + e.getMessage());
        }
        return null;
    }

    public boolean estaLibroPrestado(String isbn) {
        String sql = "SELECT COUNT(*) as count FROM prestamos WHERE libro_isbn = ? AND estado = 'PRESTADO'";
        try (Connection connection = Conexion.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, isbn);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("count") > 0;
            }
        } catch (SQLException e) {
            System.err.println("Error al verificar libro: " + e.getMessage());
        }
        return false;
    }
}