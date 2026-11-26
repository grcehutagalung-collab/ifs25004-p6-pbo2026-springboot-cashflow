package org.delcom.ifs18000springbootcashflow;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class DotEnvTest {
    static final String[] KEYS = {"DE_A", "DE_B", "DE_C", "DE_D", "DE_E", "DE_F", "DE_G", "DE_PRESET"};

    @TempDir
    Path tmp;

    @AfterEach
    void cleanUp() {
        for (String k : KEYS) {
            System.clearProperty(k);
        }
    }

    @Test
    void loadsKeyValues() throws Exception {
        System.setProperty("DE_PRESET", "asli");
        Path f = Files.writeString(tmp.resolve(".env"), String.join("\n",
                "# komentar", "", "tanpa-sama-dengan",
                "DE_A=\"dua kutip\"", "DE_B='satu kutip'", "DE_C = polos ",
                "DE_D=\"tidak ditutup", "DE_E='tidak ditutup", "DE_F=\"", "DE_G=x",
                "DE_PRESET=baru", "PATH=diabaikan"));
        DotEnv.load(f);
        assertEquals("dua kutip", System.getProperty("DE_A"));
        assertEquals("satu kutip", System.getProperty("DE_B"));
        assertEquals("polos", System.getProperty("DE_C"));
        assertEquals("\"tidak ditutup", System.getProperty("DE_D"));
        assertEquals("'tidak ditutup", System.getProperty("DE_E"));
        assertEquals("\"", System.getProperty("DE_F"));
        assertEquals("x", System.getProperty("DE_G"));
        assertEquals("asli", System.getProperty("DE_PRESET"));      // property yang sudah ada tidak ditimpa
        assertNotEquals("diabaikan", System.getProperty("PATH"));   // env OS diprioritaskan
    }

    @Test
    void missingFileIsIgnored() {
        assertDoesNotThrow(() -> DotEnv.load(tmp.resolve("tidak-ada.env")));
        assertDoesNotThrow(() -> DotEnv.load());
    }
}
