package nhom2.TranHuuKhang.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Lưu file upload vào thư mục "uploads/" cùng cấp với thư mục chạy app.
 * Trả về web path dạng "/uploads/{filename}" để hiển thị ảnh.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class FileStorageService {

    private static final Path UPLOAD_DIR = Path.of("uploads");

    /**
     * Lưu file và trả về đường dẫn web (/uploads/{filename}).
     */
    public String save(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            return null;
        }
        if (!Files.exists(UPLOAD_DIR)) {
            Files.createDirectories(UPLOAD_DIR);
        }

        String originalName = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "");
        String ext = "";
        int idx = originalName.lastIndexOf('.');
        if (idx >= 0) {
            ext = originalName.substring(idx);
        }
        String filename = UUID.randomUUID() + ext;
        Path target = UPLOAD_DIR.resolve(filename);

        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        log.info("Saved upload to {}", target.toAbsolutePath());

        // Trả về path để browser truy cập
        return "/uploads/" + filename;
    }
}
