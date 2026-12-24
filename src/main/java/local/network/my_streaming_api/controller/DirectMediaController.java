package local.network.my_streaming_api.controller;

import local.network.my_streaming_api.service.SubtitleConverterService;
import local.network.my_streaming_api.util.PathSecurityUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;

@RestController
@RequestMapping("/api/media")
@CrossOrigin(origins = "*")
public class DirectMediaController {

    @Value("${app.media.base-dir}")
    private String baseDir;

    private final SubtitleConverterService subtitleService;

    public DirectMediaController(SubtitleConverterService subtitleService) {
        this.subtitleService = subtitleService;
    }

    @GetMapping("/stream")
    public ResponseEntity<Resource> streamDirect(@RequestParam("filePath") String filePath) {
        Path targetPath = PathSecurityUtil.validateAndResolve(baseDir, filePath);
        FileSystemResource resource = new FileSystemResource(targetPath);

        if (!resource.exists()) {
            return ResponseEntity.notFound().build();
        }

        MediaType mediaType = MediaTypeFactory.getMediaType(resource)
                .orElse(MediaType.APPLICATION_OCTET_STREAM);

        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @GetMapping(value = "/subtitle", produces = "text/vtt")
    public ResponseEntity<String> getSubtitle(@RequestParam("filePath") String filePath) throws Exception {
        Path targetPath = PathSecurityUtil.validateAndResolve(baseDir, filePath);

        if (filePath.endsWith(".srt")) {
            String vttContent = subtitleService.convertSrtToVtt(targetPath);
            return ResponseEntity.ok(vttContent);
        } else {
            String content = java.nio.file.Files.readString(targetPath);
            return ResponseEntity.ok(content);
        }
    }
}
