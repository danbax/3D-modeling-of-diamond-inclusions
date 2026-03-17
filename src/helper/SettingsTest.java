package helper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

public class SettingsTest {

    private String settingsFolderLocation;
    private String settingsFileName;
    private File settingsDir;
    private File settingsFile;
    private String basicData = "{\"numberOfImages\":0,\"imagesFolder\":\"C:/\"}";

    @Before
    public void setUp() {
        settingsFolderLocation = System.getProperty("user.home") + File.separator + "diamondsModelingData";
        settingsFileName = "settings.json";
        settingsDir = new File(settingsFolderLocation);
        settingsFile = new File(settingsFolderLocation + File.separator + settingsFileName);
    }

    @After
    public void tearDown() {
        if (settingsFile.exists()) {
            settingsFile.delete();
        }
        if (settingsDir.exists() && settingsDir.isDirectory()) {
            // we will only delete it if it's empty, or delete its contents
            // to avoid nuking something important by accident, let's just delete the file we created.
            settingsFile.delete();
        }
    }

    // helper to ensure clean state
    private void clearSettingsFile() throws IOException {
        if (settingsFile.exists()) {
            settingsFile.delete();
        }
        if (!settingsDir.exists()) {
            settingsDir.mkdir();
        }
        settingsFile.createNewFile();
    }

    private void writeToSettingsFile(String content) throws IOException {
        clearSettingsFile();
        FileWriter writer = new FileWriter(settingsFile, false);
        writer.write(content);
        writer.close();
    }

    @Test
    public void testEmptyFileInitializesBasicData() throws Exception {
        clearSettingsFile(); // Ensure it exists but is empty

        Settings settings = new Settings();
        String result = settings.getSettingString();

        assertEquals("When file is empty, it should initialize to basicData", basicData, result);
    }

    @Test
    public void testReadsExistingFile() throws Exception {
        String existingContent = "{\"numberOfImages\":10,\"imagesFolder\":\"D:/custom/\"}";
        writeToSettingsFile(existingContent);

        Settings settings = new Settings();
        String result = settings.getSettingString();

        assertEquals("Should read and return exactly the existing content", existingContent, result);
    }

    @Test
    public void testAppendsToExistingString() throws Exception {
        String existingContent = "{\"numberOfImages\":5,\"imagesFolder\":\"E:/test/\"}";
        writeToSettingsFile(existingContent);

        Settings settings = new Settings();
        // First call reads it
        String firstCall = settings.getSettingString();
        assertEquals(existingContent, firstCall);

        // Second call appends to settingsString instead of replacing, as per original logic.
        // It appends the whole file again to settingsString.
        String expectedSecondCall = existingContent + existingContent;
        String secondCall = settings.getSettingString();
        assertEquals("Subsequent calls should append to the existing settingsString field", expectedSecondCall, secondCall);
    }
}
