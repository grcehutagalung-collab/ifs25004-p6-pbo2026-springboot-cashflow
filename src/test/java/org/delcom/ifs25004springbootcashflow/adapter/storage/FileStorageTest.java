package org.delcom.ifs25004springbootcashflow.adapter.storage;

import org.delcom.ifs25004springbootcashflow.domain.exception.DomainException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FileStorageTest {
    @TempDir
    Path tmp;

    static ByteArrayInputStream data() {
        return new ByteArrayInputStream(new byte[]{1, 2, 3});
    }

    @Test
    void saveAndDelete() throws Exception {
        FileStorage fs = new FileStorage(tmp.resolve("uploads").toString());
        String name = fs.save("Bukti.PNG", data());
        assertTrue(name.endsWith(".png"));
        assertTrue(Files.exists(fs.getRoot().resolve(name)));
        fs.delete(name);
        assertFalse(Files.exists(fs.getRoot().resolve(name)));
        fs.delete(name);   // sudah tidak ada: tidak error
        fs.delete(null);
        fs.delete(" ");
    }

    @Test
    void rejectsBadExtensions() {
        FileStorage fs = new FileStorage(tmp.toString());
        assertThrows(DomainException.class, () -> fs.save("a.exe", data()));
        assertThrows(DomainException.class, () -> fs.save("tanpaekstensi", data()));
        assertThrows(DomainException.class, () -> fs.save(null, data()));
    }

    @Test
    void ioFailureBecomesDomainException() throws Exception {
        Path file = Files.writeString(tmp.resolve("bukan-folder"), "x");
        FileStorage fs = new FileStorage(file.toString());
        assertTrue(assertThrows(DomainException.class, () -> fs.save("a.png", data())).getMessage().contains("Gagal"));
    }

    @Test
    void deleteFailureIsIgnored() throws Exception {
        FileStorage fs = new FileStorage(tmp.toString());
        Path dir = Files.createDirectory(tmp.resolve("folder"));
        Files.writeString(dir.resolve("isi.txt"), "x");
        assertDoesNotThrow(() -> fs.delete("folder")); // folder tidak kosong -> IOException ditelan
        assertTrue(Files.exists(dir));
    }
}
