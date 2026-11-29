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
        // each line: fully.qualified.ClassName:string1,string2,...
        Path tempFile = Files.createTempFile("readoptions", ".txt");
        try {
            String content = ""
                    + "java.lang.String:alpha,beta,gamma\n"
                    + "java.util.List:delta,epsilon\n";
            Files.writeString(tempFile, content);

            // Invoke the method under test
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(tempFile.toString());

            // Verify the map contains the expected entries
            assertNotNull("Result map should not be null", result);
            assertEquals("Map should contain exactly 2 classes", 2, result.size());

            // Verify entries for java.lang.String
            Set<String> stringSet = result.get(String.class);
            assertNotNull("String class entry should be present", stringSet);
            assertEquals("String class should have 3 values", 3, stringSet.size());
            assertTrue(stringSet.contains("alpha"));
            assertTrue(stringSet.contains("beta"));
            assertTrue(stringSet.contains("gamma"));

            // Verify entries for java.util.List
            Set<String> listSet = result.get(java.util.List.class);
            assertNotNull("List class entry should be present", listSet);
            assertEquals("List class should have 2 values", 2, listSet.size());
            assertTrue(listSet.contains("delta"));
            assertTrue(listSet.contains("epsilon"));
        } finally {
            // Clean up the temporary file
            Files.deleteIfExists(tempFile);
        }
    }
}
