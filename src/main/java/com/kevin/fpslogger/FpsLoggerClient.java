package com.kevin.fpslogger;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * FPS Logger: mencatat FPS Minecraft ke CSV setiap 1 detik.
 *
 * Output: .minecraft/fpslog/fps_<timestamp>.csv
 * Format: epoch_millis,wall_clock,fps
 *
 * Nilai FPS dibaca dari MinecraftClient.getCurrentFps(), yaitu angka
 * yang sama persis dengan yang ditampilkan layar debug F3.
 */
public class FpsLoggerClient implements ClientModInitializer {

    private static final long INTERVAL_MS = 1000L;

    private BufferedWriter writer;
    private long lastWrite = 0L;
    private final SimpleDateFormat clockFormat = new SimpleDateFormat("HH:mm:ss");

    @Override
    public void onInitializeClient() {
        try {
            File dir = new File(MinecraftClient.getInstance().runDirectory, "fpslog");
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String stamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
            File out = new File(dir, "fps_" + stamp + ".csv");

            writer = new BufferedWriter(new FileWriter(out));
            writer.write("epoch_millis,wall_clock,fps");
            writer.newLine();
            writer.flush();

            System.out.println("[FpsLogger] Logging ke: " + out.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("[FpsLogger] Gagal membuat file log: " + e.getMessage());
            return;
        }

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            long now = System.currentTimeMillis();
            if (now - lastWrite < INTERVAL_MS) {
                return;
            }
            lastWrite = now;

            int fps = client.getCurrentFps();

            try {
                writer.write(now + "," + clockFormat.format(new Date(now)) + "," + fps);
                writer.newLine();
                writer.flush();
            } catch (IOException e) {
                System.err.println("[FpsLogger] Gagal menulis: " + e.getMessage());
            }
        });

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            try {
                if (writer != null) {
                    writer.flush();
                    writer.close();
                }
            } catch (IOException ignored) {
            }
        }));
    }
}
