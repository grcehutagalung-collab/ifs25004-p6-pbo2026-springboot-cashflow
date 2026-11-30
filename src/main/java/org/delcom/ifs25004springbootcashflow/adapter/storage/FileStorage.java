package org.delcom.ifs25004springbootcashflow.adapter.storage;

import org.delcom.ifs25004springbootcashflow.domain.exception.DomainException;
import org.delcom.ifs25004springbootcashflow.domain.exception.ValidationException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** Menyimpan upload ke UPLOAD_DIR dengan nama UUID; mengembalikan nama file (path relatif). */
public class FileStorage {
    private static final Set<String> ALLOWED = Set.of("png", "jpg", "jpeg", "gif", "webp");

    private final Path root;

    public FileStorage(String uploadDir) {
        this.root = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public Path getRoot() {
        return root;
    }

    public String save(String originalName, InputStream data) throws DomainException {
        String ext = extensionOf(originalName);
        if (!ALLOWED.contains(ext)) {
            throw new ValidationException("Format file tidak didukung (gunakan png, jpg, jpeg, gif, atau webp)");
        }
        String name = UUID.randomUUID() + "." + ext;
        try {
            Files.createDirectories(root);
            Files.copy(data, root.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new DomainException("Gagal menyimpan file: " + e.getMessage());
        }
        return name;
    }

    public void delete(String name) {
        if (name == null || name.isBlank()) {
            return;
        }
        try {
            Files.deleteIfExists(root.resolve(Path.of(name).getFileName().toString()));
        } catch (IOException ignored) {
            // file gagal dihapus tidak menggagalkan proses bisnis
        }
    }

    private static String extensionOf(String fileName) {
        if (fileName == null) {
            return "";
        }
        int dot = fileName.lastIndexOf('.');
        return dot < 0 ? "" : fileName.substring(dot + 1).toLowerCase(Locale.ROOT);
    }
}
