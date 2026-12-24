package local.network.my_streaming_api.controller;

import local.network.my_streaming_api.util.PathSecurityUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@RestController
@RequestMapping("/api/browser")
@CrossOrigin(origins = "*")
public class FileBrowserController {

    @Value("${app.media.base-dir}")
    private String baseDir;

    @GetMapping("/list")
    public List<FileInfo> listFiles(@RequestParam(name = "folderPath", required = false, defaultValue = "") String folderPath) throws Exception {
        Path targetPath = PathSecurityUtil.validateAndResolve(baseDir, folderPath);

        try (Stream<Path> paths = Files.list(targetPath)) {
            return paths
                    .filter(path ->
                            Files.isDirectory(path) || (Files.isRegularFile(path) && path.toString().toLowerCase().endsWith(".flac") || path.toString().toLowerCase().endsWith(".mkv") || path.toString().toLowerCase().endsWith(".mp3") || path.toString().toLowerCase().endsWith(".m2ts"))
                    )
                    .map(path -> {
                File file = path.toFile();
                return new FileInfo(
                        file.getName(),
                        file.isDirectory(),
                        file.length(),
                        folderPath.isEmpty() ? file.getName() : folderPath + "/" + file.getName()
                );
            }).collect(Collectors.toList());
        }
    }

    public record FileInfo(String name, boolean isDirectory, long size, String relativePath) {}
}
