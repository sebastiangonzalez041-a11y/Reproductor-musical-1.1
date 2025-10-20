package utilidades;

import java.io.FileInputStream;
import javazoom.jl.player.Player;

public class ReproductorAudio {
    private static Player player;
    private static Thread thread;

    public static void reproducir(String ruta) {
        detener();
        thread = new Thread(() -> {
            try {
                FileInputStream fis = new FileInputStream(ruta);
                player = new Player(fis);
                player.play();
            } catch (Exception e) {
                System.out.println("Error al reproducir: " + e.getMessage());
            }
        });
        thread.start();
    }

    public static void detener() {
        try {
            if (player != null) player.close();
            if (thread != null && thread.isAlive()) thread.interrupt();
        } catch (Exception e) {
            System.out.println("Error al detener: " + e.getMessage());
        }
    }
}
