package helper;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;

import static org.junit.Assert.*;

public class ImagesLoaderTest {

    private Path tempDir;
    private ImagesLoader loader;

    @Before
    public void setUp() throws IOException {
        loader = new ImagesLoader();
        tempDir = Files.createTempDirectory("images_test");
    }

    @After
    public void tearDown() {
        if (tempDir != null) {
            File[] files = tempDir.toFile().listFiles();
            if (files != null) {
                for (File f : files) {
                    f.delete();
                }
            }
            tempDir.toFile().delete();
        }
    }

    private void createDummyImage(String filename) throws IOException {
        File file = new File(tempDir.toFile(), filename);
        BufferedImage img = new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB);
        String format = filename.substring(filename.lastIndexOf('.') + 1);
        ImageIO.write(img, format, file);
    }

    private void createDummyTextFile(String filename) throws IOException {
        File file = new File(tempDir.toFile(), filename);
        Files.write(file.toPath(), "dummy content".getBytes());
    }

    @Test
    public void testGetImages_WithValidImagesAndTextFiles() throws IOException {
        createDummyImage("test1.png");
        createDummyImage("test2.jpg");
        createDummyTextFile("test3.txt");

        ArrayList<BufferedImage> images = loader.getImages(tempDir.toString());

        assertNotNull(images);
        assertEquals(2, images.size());
    }

    @Test
    public void testGetImages_EmptyFolder() {
        ArrayList<BufferedImage> images = loader.getImages(tempDir.toString());

        assertNotNull(images);
        assertEquals(0, images.size());
    }

    @Test
    public void testGetImages_NonExistentFolder() {
        ArrayList<BufferedImage> images = loader.getImages(tempDir.toString() + "/non_existent");

        assertNull(images);
    }

    @Test
    public void testGetImages_OnlyTextFiles() throws IOException {
        createDummyTextFile("test1.txt");
        createDummyTextFile("test2.doc");

        ArrayList<BufferedImage> images = loader.getImages(tempDir.toString());

        assertNotNull(images);
        assertEquals(0, images.size());
    }

    @Test
    public void testGetImages_FilePathInsteadOfFolder() throws IOException {
        createDummyTextFile("test1.txt");
        File file = new File(tempDir.toFile(), "test1.txt");

        ArrayList<BufferedImage> images = loader.getImages(file.getAbsolutePath());

        assertNull(images);
    }
}
