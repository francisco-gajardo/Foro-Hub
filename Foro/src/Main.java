public class Main {
    public static void main(String[] args) {
        ConexionBD.inicializarBD();

        Foro foro = new Foro();

        if (foro.login()) {
            foro.menu();
        }
    }
}
