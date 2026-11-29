package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Map;

import static org.junit.Assert.*;

public class MetaUtils_loadMapDefinition_22_STest {

    @Test
    public void testLoadMapDefinition() throws IOException, URISyntaxException {
        // ------------------------------------------------------------
        // Arrange – create a temporary resource file on the test classpath
        // ------------------------------------------------------------
        // Resolve the root of the test‑class classpath (e.g. target/test-classes)
        Path classpathRoot = Paths.get(getClass().getClassLoader().getResource("").toURI());

        // Build the full path for the temporary resource
        Path resourcePath = classpathRoot.resolve("com/cedarsoftware/io/testMap.properties");
        Files.createDirectories(resourcePath.getParent());

        // Content follows the format expected by MetaUtils.loadMapDefinition:
        //   * key=value pairs
        //   * optional whitespace around the separator
        //   * comment lines starting with '#'
        String content = ""
                + "key1=value1\n"
                + "key2 = value2\n"
                + "# this is a comment and must be ignored\n"
                + "key3= value3\n";

        Files.write(resourcePath, content.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);

        // ------------------------------------------------------------
        // Act – invoke the method under test
        // ------------------------------------------------------------
        // The resource name is the path relative to the class‑path root
        Map<String, String> result = MetaUtils.loadMapDefinition("com/cedarsoftware/io/testMap.properties");

        // ------------------------------------------------------------
        // Assert – verify the map contains the expected entries
        // ------------------------------------------------------------
        assertNotNull("Resulting map must not be null", result);
        assertEquals("Map should contain exactly three entries (comments ignored)", 3, result.size());
        assertEquals("value1", result.get("key1"));
        assertEquals("value2", result.get("key2"));
        assertEquals("value3", result.get("key3"));

        // ------------------------------------------------------------
        // Clean‑up – delete the temporary resource file
        // ------------------------------------------------------------
        Files.deleteIfExists(resourcePath);
    }
}
