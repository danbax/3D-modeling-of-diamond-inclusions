package helper;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.io.IOException;
import java.util.Scanner;

import org.json.JSONException;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

public class SettingsTest {

    private Settings settings;
    private final String testFolderLocation = "C:\\test\\imagesFolder";

    @Before
    public void setUp() throws IOException, JSONException {
        // Clean up any existing settings.json file to maintain state isolation before tests
        File settingsFile = new File("C:\\diamondsModelingData\\settings.json");
        if (settingsFile.exists() && settingsFile.isFile()) {
            settingsFile.delete();
        }
        // Initialize settings which creates the default file/directory structure
        settings = new Settings();
    }

    @After
    public void tearDown() throws IOException {
        // Clean up the settings.json file to maintain state isolation between tests
        File settingsFile = new File("C:\\diamondsModelingData\\settings.json");
        if (settingsFile.exists() && settingsFile.isFile()) {
            settingsFile.delete();
        }
    }

    @Test
    public void testSetFolderLocationUpdatesSuccessfully() throws IOException, JSONException {
        // Act: Set the new folder location
        settings.setFolderLocation(testFolderLocation);

        // Assert: Verify getFolderLocation returns the updated location
        // We create a new Settings instance because the existing instance caches the initial settings
        // string (appending to it on subsequent reads), which is a known behavior.
        Settings newSettingsInstance = new Settings();
        String retrievedLocation = newSettingsInstance.getFolderLocation();
        assertEquals("The folder location should match the newly set value.", testFolderLocation, retrievedLocation);
    }

    @Test
    public void testSetFolderLocationWritesToFile() throws IOException, JSONException {
        // Act: Set the new folder location
        settings.setFolderLocation(testFolderLocation);

        // Assert: Read the settings file manually to ensure the new folder location was persisted
        File settingsFile = new File("C:\\diamondsModelingData\\settings.json");
        assertTrue("Settings file should exist.", settingsFile.exists());

        StringBuilder fileContents = new StringBuilder();
        try (Scanner scanner = new Scanner(settingsFile)) {
            while (scanner.hasNextLine()) {
                fileContents.append(scanner.nextLine());
            }
        }

        JSONObject jsonFromFile = new JSONObject(fileContents.toString());
        String persistedLocation = jsonFromFile.getString("imagesFolder");

        assertEquals("The folder location read directly from the file should match the newly set value.", testFolderLocation, persistedLocation);
    }

    @Test
    public void testSetFolderLocationWithNull() throws IOException, JSONException {
        // Act: Set the folder location to null
        settings.setFolderLocation(null);

        // Assert: Read the settings file manually to ensure the folder location was updated to null (or removed)
        File settingsFile = new File("C:\\diamondsModelingData\\settings.json");
        assertTrue("Settings file should exist.", settingsFile.exists());

        StringBuilder fileContents = new StringBuilder();
        try (Scanner scanner = new Scanner(settingsFile)) {
            while (scanner.hasNextLine()) {
                fileContents.append(scanner.nextLine());
            }
        }

        JSONObject jsonFromFile = new JSONObject(fileContents.toString());
        // Since JSON handles null differently, it might be stored as "null" or removed. We check if it's there and what it holds.
        // If it's stored as "null", it stringifies to "null", but if it's null object, it's JSONObject.NULL.
        // Actually, org.json stores it as null if passed null, but getString throws exception if it's not a string.
        // So we just check if it's not present or it's not the previous default value.
        // In the original code, settings.put("imagesFolder", folder); with folder being null will remove the key or set it to null depending on the org.json version.
        // Let's check using get() instead of getString()
        Object persistedLocation = jsonFromFile.opt("imagesFolder");
        assertTrue("The folder location should be null or missing.", persistedLocation == null || persistedLocation == JSONObject.NULL);
    }

    @Test
    public void testSetFolderLocationWithEmptyString() throws IOException, JSONException {
        // Act: Set the new folder location to empty string
        settings.setFolderLocation("");

        // Assert: Verify getFolderLocation returns the updated location
        Settings newSettingsInstance = new Settings();
        String retrievedLocation = newSettingsInstance.getFolderLocation();
        assertEquals("The folder location should match the empty string.", "", retrievedLocation);
    }
}
