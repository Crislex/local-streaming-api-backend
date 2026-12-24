package local.network.my_streaming_api.service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class SubtitleConverterService {
    public String convertSrtToVtt(Path srtPath) throws IOException {
        String content = Files.readString(srtPath);
        // Formato VTT requiere encabezado WEBVTT y puntos en lugar de comas en tiempos
        String vttContent = "WEBVTT\n\n" + content.replaceAll("(\\d{2}:\\d{2}:\\d{2}),(\\d{3})", "$1.$2");
        return vttContent;
    }
}
