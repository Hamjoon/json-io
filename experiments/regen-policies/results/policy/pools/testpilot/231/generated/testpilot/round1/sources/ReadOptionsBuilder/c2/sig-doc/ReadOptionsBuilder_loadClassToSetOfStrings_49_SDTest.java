package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SDTest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException {
        // ------------------------------------------------------------
        // 1. Create a temporary file that mimics the expected format.
        // ------------------------------------------------------------
        // Expected format (one entry per line):
        //   fully.qualified.ClassName=comma,separated,field,names
        // For the purpose of the test we use java.lang.String which is
        // guaranteed to be present on every JVM.
        Path tempFile = Files.createTempFile("readoptions", ".txt");
        try {
            String content = "java.lang.String=length,substring,trim\n" +
                             "java.util.List=add,remove,clear";
            Files.writeString(tempFile, content);

            // ------------------------------------------------------------
            // 2. Invoke the method under test.
            // ------------------------------------------------------------
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(tempFile.toString());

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
            Files.deleteIfExists(tempFile);
        }
    }
}
