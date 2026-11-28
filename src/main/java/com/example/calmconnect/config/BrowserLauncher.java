package com.example.calmconnect.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

/**
 * When the app has finished starting, prints a clickable link and opens the app in the default browser.
 * Turn the automatic opening off with:  app.open-browser=false
 */
@Component
public class BrowserLauncher {

    private static final Logger log = LoggerFactory.getLogger(BrowserLauncher.class);

    private final boolean openBrowser;
    private final String port;

    public BrowserLauncher(@Value("${app.open-browser:true}") boolean openBrowser,
                           @Value("${server.port:8081}") String port) {
        this.openBrowser = openBrowser;
        this.port = port;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        String url = "http://localhost:" + port + "/index.html";
        log.info("\n\n  ==> Calm Connect is ready. Ctrl+Click to open: {}\n", url);

        if (!openBrowser) {
            return;
        }
        try {
            String os = System.getProperty("os.name", "").toLowerCase();
            if (os.contains("win")) {
                new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
            } else if (os.contains("mac")) {
                new ProcessBuilder("open", url).start();
            } else {
                new ProcessBuilder("xdg-open", url).start();
            }
        } catch (Exception e) {
            log.warn("Could not open the browser automatically. Use the link above.");
        }
    }
}
