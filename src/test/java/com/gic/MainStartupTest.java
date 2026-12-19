package com.gic;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class MainStartupTest {
    public static class CaptureListener implements ApplicationListener<ApplicationReadyEvent> {
        static final AtomicReference<ConfigurableApplicationContext> context = new AtomicReference<>();
        @Override public void onApplicationEvent(ApplicationReadyEvent event) { context.set(event.getApplicationContext()); }
    }
    @Test void mainStartsTheApplicationWithTheTestProfile() {
        try {
            AtlasTradeControlApplication.main(new String[]{"--spring.profiles.active=test", "--spring.main.web-application-type=none", "--context.listener.classes=com.gic.MainStartupTest$CaptureListener"});
            assertNotNull(CaptureListener.context.get());
            assertTrue(CaptureListener.context.get().isActive());
        } finally {
            ConfigurableApplicationContext context = CaptureListener.context.getAndSet(null);
            if (context != null) context.close();
        }
    }
}
