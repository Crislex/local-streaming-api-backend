package local.network.my_streaming_api.controller;

import local.network.my_streaming_api.service.HlsTranscoderService;
import local.network.my_streaming_api.util.PathSecurityUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/hls")
@CrossOrigin(origins = "*")
public class HlsController {

    @Value("${app.media.base-dir}")
    private String baseDir;

    @Value("${app.media.temp-hls-dir}")
    private String tempHlsDir;

    private final HlsTranscoderService hlsService;

    public HlsController(HlsTranscoderService hlsService) {
        this.hlsService = hlsService;
    }

    // Endpoint para iniciar la transcodificación y obtener el .m3u8
    @GetMapping("/start")
    public ResponseEntity<String> startStream(@RequestParam("filePath") String filePath) throws Exception {
        Path inputPath = PathSecurityUtil.validateAndResolve(baseDir, filePath);
        Path playlist = hlsService.getOrStartHlsStream(inputPath);

        String fileHash = Integer.toHexString(inputPath.toString().hashCode());
        // Retorna la URL relativa para cpnsumir los fragmentos
        return ResponseEntity.ok("/api/hls/resource/" + fileHash + "/index.m3u8");
    }

    // Endpoint para servir la lista .m3u8 y los segmentos .ts
    @GetMapping("/resource/{fileHash}/{filename}")
    public ResponseEntity<Resource> getHlsResource(@PathVariable("fileHash") String fileHash, @PathVariable("filename") String filename) {
        Path resourcePath = Paths.get(tempHlsDir, fileHash, filename);
        FileSystemResource resource = new FileSystemResource(resourcePath);

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        String contentType = filename.endsWith(".m3u8") ? "application/x-mpegURL" : "video/MP2T";

        return ResponseEntity.ok()
                .header("Content-Type", contentType)
                .body(resource);
    }
}
