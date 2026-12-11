package com.skillswap;

import com.skillswap.service.SkillSwapService;
import com.skillswap.storage.FileDataStore;
import com.skillswap.ui.Theme;
import com.skillswap.ui.WelcomeFrame;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.SwingUtilities;

/**
 * Application entry point for the Skill Swap desktop platform.
 */
public final class SkillSwapApp {
    private static final Path DEFAULT_DB_PATH = Paths.get("data", "skillswap-db.json");

    private SkillSwapApp() {
    }

    public static void main(String[] args) {
        Theme.applyGlobalDefaults();
        FileDataStore store = new FileDataStore(DEFAULT_DB_PATH);
        SkillSwapService service = new SkillSwapService(store);

        SwingUtilities.invokeLater(() -> new WelcomeFrame(service).setVisible(true));
    }
}
