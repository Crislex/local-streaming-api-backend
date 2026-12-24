package local.network.my_streaming_api.util;

import java.nio.file.Path;
import java.nio.file.Paths;

public class PathSecurityUtil {
    public static Path validateAndResolve(String baseDir, String relativePath) {
        Path targetPath = Paths.get(baseDir, relativePath).normalize();
        Path basePath = Paths.get(baseDir).normalize();

        if (!targetPath.startsWith(basePath)) {
            throw new SecurityException("Intento de acceso fuera del directorio permitido.");
        }

        return targetPath;
    }
}
