package org.delcom.ifs18000springbootcashflow;

import com.vaadin.flow.server.PWA;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class AppTest {
    @Test
    void appIsConfigured() {
        assertNotNull(App.class.getAnnotation(SpringBootApplication.class));
        assertNotNull(App.class.getAnnotation(PWA.class));
    }
}
