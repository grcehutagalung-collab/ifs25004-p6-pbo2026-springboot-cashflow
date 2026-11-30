package org.delcom.ifs25004springbootcashflow.config;

import org.delcom.ifs25004springbootcashflow.adapter.storage.FileStorage;
import org.delcom.ifs25004springbootcashflow.domain.repository.IUserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.mock.web.MockServletContext;
import org.springframework.web.context.support.GenericWebApplicationContext;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AppConfigTest {
    @TempDir
    Path tmp;

    @Test
    void wiresBeansAndSeedsAdmin() throws Exception {
        var ds = new DriverManagerDataSource("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
        AppConfig config = new AppConfig();

        IUserRepository users = config.userRepository(ds);
        var txs = config.transactionRepository(ds, users);
        var finance = config.financeUseCase(txs);
        assertNotNull(config.financeAiService("http://x", "k", "m"));
        assertNotNull(config.financeAiUseCase(config.financeAiService("", "", ""), finance));
        var auth = config.authUseCase(users);
        assertNotNull(config.userUseCase(users));
        assertNotNull(config.financePresenter());

        ApplicationRunner runner = config.seedRootAdmin(auth, "root", "rootpw");
        runner.run(null);
        runner.run(null); // idempotent
        assertTrue(users.findByUsername("root").orElseThrow().isAdmin());
        assertEquals(1, users.findAll().size());
    }

    @Test
    void mapsUploadsFolder() {
        for (String dir : new String[]{tmp.toString(), tmp.resolve("belum-ada").toString()}) {
            FileStorage fs = new AppConfig().fileStorage(dir);
            WebMvcConfigurer cfg = new AppConfig().uploadsMapping(fs);
            ResourceHandlerRegistry registry = new ResourceHandlerRegistry(new GenericWebApplicationContext(), new MockServletContext());
            cfg.addResourceHandlers(registry);
            assertTrue(registry.hasMappingForPattern("/uploads/**"));
        }
    }
}
