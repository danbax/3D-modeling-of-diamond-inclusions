package helper;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class SettingsTest {

    @Rule
    public TemporaryFolder tempFolder = new TemporaryFolder();

    private Settings settings;
    private String settingsFilePath;

    @Before
    public void setUp() throws IOException {
        String customFolderLocation = tempFolder.getRoot().getAbsolutePath();
        String customFileName = "test_settings.json";
        settings = new Settings(customFolderLocation, customFileName);
        settingsFilePath = customFolderLocation + "\\" + customFileName;
    }

    @Test
    public void testPutSettingsStringWritesCorrectContent() throws IOException {
        String testJson = "{\"numberOfImages\":5,\"imagesFolder\":\"D:/Test\"}";
        settings.putSettingsString(testJson);

        File file = new File(settingsFilePath);
        assertTrue("Settings file should exist", file.exists());

        String content = new String(Files.readAllBytes(Paths.get(settingsFilePath)));
        assertEquals("File content should match the written JSON", testJson, content);
    }

    @Test
    public void testPutSettingsStringOverwritesExistingContent() throws IOException {
        String initialJson = "{\"initial\":true}";
        settings.putSettingsString(initialJson);

        String updatedJson = "{\"initial\":false,\"added\":true}";
        settings.putSettingsString(updatedJson);

        String content = new String(Files.readAllBytes(Paths.get(settingsFilePath)));
        assertEquals("File content should be completely overwritten by the second call", updatedJson, content);
    }

    @Test
    public void testPutSettingsStringWithEmptyString() throws IOException {
        String initialJson = "{\"initial\":true}";
        settings.putSettingsString(initialJson);

        settings.putSettingsString("");

        String content = new String(Files.readAllBytes(Paths.get(settingsFilePath)));
        assertEquals("File content should be empty string", "", content);
    }
}
