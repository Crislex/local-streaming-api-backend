package local.network.my_streaming_api.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
public class HlsTranscoderService {

    @Value("${app.media.temp-hls-dir}")
    private String tempHlsDir;

    @Value("${app.ffmpeg.executable}")
    private String ffmpegExecutable;

    public Path getOrStartHlsStream(Path inputFile) throws IOException, InterruptedException {
        // Se genera una carpeta usando el hash de la ruta del archivo
        String fileHash = Integer.toHexString(inputFile.toString().hashCode());
        Path outputFolder = Paths.get(tempHlsDir, fileHash);
        Path playlistFile = outputFolder.resolve("index.m3u8");

        // Si el archivo .m3u8 ya existe, reutilizamos la sesión de transcodificación
        if (Files.exists(playlistFile)) {
            return playlistFile;
        }

        Files.createDirectories(outputFolder);

        // Comando FFmepg para transcodificar a HLS al vuelo
        ProcessBuilder processBuilder = new ProcessBuilder(
                ffmpegExecutable,
                "-i", inputFile.toString(),
                "-c:v", "libx264",           // Convertir video a H.264 (compatible con todos los navegadores)
                "-preset", "ultrafast",      // Mínimo uso de latencia para inicio rápido
                "-crf", "23",                // Calidad de video equilibrada
                "-c:a", "aac",               // Convertir audio a AAC
                "-ac", "2",                  // Stereo
                "-b:a", "192k",
                "-hls_time", "4",            // Duración de cada fragmento .ts (4 segundos)
                "-hls_list_size", "0",       // Mantener todos los fragmentos en la lista
                "-f", "hls",
                playlistFile.toString()
        );

        processBuilder.redirectError(ProcessBuilder.Redirect.INHERIT); // Muesta logs de FFmepg en consola de Java
        processBuilder.start();

        // Esperar brevemente a que se genere el archivo inicial .m3u8
        int attempts = 0;
        while (!Files.exists(playlistFile) && attempts < 20) {
            Thread.sleep(500);
            attempts++;
        }

        return playlistFile;
    }
}
