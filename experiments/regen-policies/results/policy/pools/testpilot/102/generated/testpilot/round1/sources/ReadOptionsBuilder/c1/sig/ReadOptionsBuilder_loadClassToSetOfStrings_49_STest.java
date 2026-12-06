package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_STest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException {
        // Prepare a temporary file with the expected format:
        //   fully.qualified.ClassName=comma,separated,values
        String content = ""
                + "java.lang.String=foo, bar ,baz\n"
                + "java.util.ArrayList=qux\n";

        Path tempFile = Files.createTempFile("readoptionsbuilder-test", ".txt");
        Files.writeString(tempFile, content);

        try {
            // Call the method under test
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(tempFile.toString());

            // Verify that both classes are present
            assertNotNull("Result map should not be null", result);
            assertEquals("Map should contain exactly 2 entries", 2, result.size());

            // Verify entries for java.lang.String
            Set<String> stringSet = result.get(String.class);
            assertNotNull("String class entry should exist", stringSet);
            assertEquals("String class should have 3 values", 3, stringSet.size());
            assertTrue(stringSet.contains("foo"));
            assertTrue(stringSet.contains("bar"));
            assertTrue(stringSet.contains("baz"));

            // Verify entries for java.util.ArrayList
            Set<String> listSet = result.get(java.util.ArrayList.class);
            assertNotNull("ArrayList class entry should exist", listSet);
            assertEquals("ArrayList class should have 1 value", 1, listSet.size());
            assertTrue(listSet.contains("qux"));
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempFile);
        }
    }
}
