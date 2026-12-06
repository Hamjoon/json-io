package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SDTest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException, URISyntaxException {
        // ------------------------------------------------------------
        // 1. Create a temporary resource file in the same package as this test.
        // ------------------------------------------------------------
        // The ReadOptionsBuilder.loadClassToSetOfStrings(String) method expects
        // the file to be located on the class‑path (i.e. in the resources folder).
        // By writing the file into the directory that contains the compiled test
        // class we make it available as a class‑path resource for the duration of
        // the test.
        Path packageDir = Paths.get(
                ReadOptionsBuilder_loadClassToSetOfStrings_49_SDTest.class
                        .getResource("")
                        .toURI());

        Path tempResource = Files.createTempFile(packageDir, "readoptions", ".txt");
        try {
            String content = "java.lang.String=length,substring,trim\n" +
                             "java.util.List=add,remove,clear";
            Files.writeString(tempResource, content);

            // ------------------------------------------------------------
            // 2. Invoke the method under test using only the file name.
            // ------------------------------------------------------------
            // The method will look for the file as a resource relative to the
            // class‑path, so we pass just the file name (no directory).
            String resourceName = tempResource.getFileName().toString();
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(resourceName);

            // ------------------------------------------------------------
            // 3. Verify the map contains the expected keys and values.
            // ------------------------------------------------------------
            assertNotNull("Result map must not be null", result);
            assertEquals("Map should contain exactly two entries", 2, result.size());

            // Verify entry for java.lang.String
            Set<String> stringFields = result.get(String.class);
            assertNotNull("String entry must be present", stringFields);
            assertEquals("String entry should contain three field names", 3, stringFields.size());
            assertTrue(stringFields.contains("length"));
            assertTrue(stringFields.contains("substring"));
            assertTrue(stringFields.contains("trim"));

            // Verify entry for java.util.List
            Set<String> listFields = result.get(java.util.List.class);
            assertNotNull("List entry must be present", listFields);
            assertEquals("List entry should contain three field names", 3, listFields.size());
            assertTrue(listFields.contains("add"));
            assertTrue(listFields.contains("remove"));
            assertTrue(listFields.contains("clear"));
        } finally {
            // Clean up the temporary file regardless of test outcome.
            Files.deleteIfExists(tempResource);
        }
    }
}
