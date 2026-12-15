package ani.rss.service;

import ani.rss.config.DefaultConfigFactory;
import ani.rss.entity.Config;
import ani.rss.util.other.ConfigUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class ScrapeServiceTest {

    private final ScrapeService scrapeService = new ScrapeService();

    private Boolean originalScrapeImage;

    @TempDir
    private Path tempDir;

    @BeforeEach
    void setUp() {
        originalScrapeImage = ConfigUtil.CONFIG.getScrapeImage();
    }

    @AfterEach
    void tearDown() {
        ConfigUtil.CONFIG.setScrapeImage(originalScrapeImage);
    }

    @Test
    void disabledScrapeImageDoesNotCreateOrTouchFiles() throws Exception {
        ConfigUtil.CONFIG.setScrapeImage(false);

        // 不创建新图片，即使强制刮削
        File newFile = tempDir.resolve("poster.jpg").toFile();
        scrapeService.saveImages("/poster.jpg", newFile, true);
        assertFalse(newFile.exists());

        // 已有图片不删除、不改动，即使强制刮削
        Path existing = tempDir.resolve("fanart.jpg");
        Files.writeString(existing, "existing");
        scrapeService.saveImages("/fanart.jpg", existing.toFile(), true);
        assertEquals("existing", Files.readString(existing));

        // 关闭时在访问 TMDB 信息与图片列表 API 之前直接返回
        assertDoesNotThrow(() -> scrapeService.saveTmdbImages(null, tempDir.toString(), true));
    }

    @Test
    void missingScrapeImageKeepsDownloadingImages() {
        // 旧配置缺失该字段时保持原行为
        ConfigUtil.CONFIG.setScrapeImage(null);
        assertTrue(scrapeService.scrapeImageEnabled());

        ConfigUtil.CONFIG.setScrapeImage(true);
        assertTrue(scrapeService.scrapeImageEnabled());

        ConfigUtil.CONFIG.setScrapeImage(false);
        assertFalse(scrapeService.scrapeImageEnabled());
    }

    @Test
    void defaultConfigEnablesScrapeImage() {
        Config config = DefaultConfigFactory.create();
        assertEquals(Boolean.TRUE, config.getScrapeImage());
        assertEquals(Boolean.FALSE, config.getScrapeImageOnlyMainFanart());
    }
}
