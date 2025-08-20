import java.sql.*;
import java.util.Scanner;

public class Foro {
    private final Scanner scanner = new Scanner(System.in);
    private int usuarioId;

    public boolean login() {
        System.out.print("Ingrese su nombre de usuario: ");
        String nombre = scanner.nextLine();

        System.out.print("Ingrese su clave: ");
        String clave = scanner.nextLine();

        try (Connection conn = ConexionBD.conectar()) {
            String sql = "SELECT id FROM usuarios WHERE nombre = ? AND clave = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, nombre);
            stmt.setString(2, clave);

            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                usuarioId = rs.getInt("id");
                System.out.println("¡Inicio de sesión exitoso!");
                return true;
            } else {
                System.out.println("Usuario o clave incorrectos.");
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Error al iniciar sesión: " + e.getMessage());
            return false;
        }
    }

    public void menu() {
        int opcion;

        do {
            System.out.println("\n--- FORO ---");
            System.out.println("1) Ver mensajes");
            System.out.println("2) Publicar mensaje");
            System.out.println("3) Salir");
            System.out.print("Seleccione una opción: ");
            opcion = Integer.parseInt(scanner.nextLine());

            switch (opcion) {
                case 1 -> verMensajes();
                case 2 -> publicarMensaje();
                case 3 -> System.out.println("Saliendo del foro...");
                default -> System.out.println("Opción inválida.");
            }

        } while (opcion != 3);
    }

    private void verMensajes() {
        try (Connection conn = ConexionBD.conectar()) {
            String sql = """
                SELECT u.nombre, m.contenido, m.fecha
                FROM mensajes m
                JOIN usuarios u ON m.usuario_id = u.id
                ORDER BY m.fecha DESC;
            """;
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            System.out.println("\n--- MENSAJES DEL FORO ---");
            while (rs.next()) {
                System.out.printf("[%s] %s: %s%n",
                        rs.getString("fecha"),
                        rs.getString("nombre"),
                        rs.getString("contenido"));
            }

        } catch (SQLException e) {
            System.out.println("Error al obtener mensajes: " + e.getMessage());
        }
    }

    private void publicarMensaje() {
        System.out.print("Escribe tu mensaje: ");
        String mensaje = scanner.nextLine();

        try (Connection conn = ConexionBD.conectar()) {
            String sql = "INSERT INTO mensajes (usuario_id, contenido) VALUES (?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setInt(1, usuarioId);
            stmt.setString(2, mensaje);
            stmt.executeUpdate();

            System.out.println("Mensaje publicado con éxito.");

        } catch (SQLException e) {
            System.out.println("Error al publicar mensaje: " + e.getMessage());
        }
    }
}
