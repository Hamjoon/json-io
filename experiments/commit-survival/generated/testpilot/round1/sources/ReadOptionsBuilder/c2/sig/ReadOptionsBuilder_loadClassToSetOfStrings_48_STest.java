package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

/**
 * Tests for the private static method
 * {@link ReadOptionsBuilder#loadClassToSetOfStrings(String)}.
 *
 * The method reads a simple text file where each line has the format:
 *   fully.qualified.ClassName=comma,separated,values
 *
 * This test creates a temporary file with known content, invokes the method,
 * and verifies that the resulting map contains the expected classes and
 * string sets.
 */
public class ReadOptionsBuilder_loadClassToSetOfStrings_48_STest {

    @Test
    public void testLoadClassToSetOfStrings() throws Exception {
        // Prepare a temporary file with known content
        Path tempFile = Files.createTempFile("readoptions", ".txt");
        try {
            String content = ""
                    + "java.lang.String=alpha,beta,gamma\n"
                    + "java.util.List=one,two\n";
            Files.writeString(tempFile, content);

            // Invoke the method under test
            Map<Class<?>, Set<String>> result =
                    ReadOptionsBuilder.loadClassToSetOfStrings(tempFile.toString());

            // Verify the map size
            assertEquals("Map should contain two entries", 2, result.size());

            // Verify entry for java.lang.String
            Set<String> stringSet = result.get(String.class);
            assertNotNull("Entry for java.lang.String should exist", stringSet);
            assertEquals("String set should contain three elements", 3, stringSet.size());
            assertTrue(stringSet.contains("alpha"));
            assertTrue(stringSet.contains("beta"));
            assertTrue(stringSet.contains("gamma"));

            // Verify entry for java.util.List
            Set<String> listSet = result.get(java.util.List.class);
            assertNotNull("Entry for java.util.List should exist", listSet);
            assertEquals("List set should contain two elements", 2, listSet.size());
            assertTrue(listSet.contains("one"));
            assertTrue(listSet.contains("two"));
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempFile);
        }
    }
}
