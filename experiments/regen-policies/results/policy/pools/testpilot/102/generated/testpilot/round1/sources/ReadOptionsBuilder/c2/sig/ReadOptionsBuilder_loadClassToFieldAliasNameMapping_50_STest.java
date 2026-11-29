package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_50_STest {

    // Simple class used for the alias mapping test
    public static class SampleClass {
        public String original;
    }

    @Test
    public void testLoadClassToFieldAliasNameMapping() throws IOException {
        // Create a temporary file that will hold the alias mapping definition
        File temp = File.createTempFile("aliasMapping", ".txt");
        try {
            // Write a single mapping line:
            // fully‑qualified class name : aliasName = actualFieldName
            String mappingLine = SampleClass.class.getName() + ":alias=original";
            try (FileWriter writer = new FileWriter(temp)) {
                writer.write(mappingLine);
                writer.flush();
            }

            // Invoke the method under test
            Map<Class<?>, Map<String, String>> result =
                    ReadOptionsBuilder.loadClassToFieldAliasNameMapping(temp.getAbsolutePath());

            // Verify the result is not null and contains the expected entries
            assertNotNull("Resulting map should not be null", result);
            assertTrue("Result should contain SampleClass as a key", result.containsKey(SampleClass.class));

            Map<String, String> fieldMap = result.get(SampleClass.class);
            assertNotNull("Field map for SampleClass should not be null", fieldMap);
            assertEquals("Alias 'alias' should map to field name 'original'",
                    "original", fieldMap.get("alias"));
        } finally {
            // Clean up the temporary file
            if (temp.exists()) {
                //noinspection ResultOfMethodCallIgnored
                temp.delete();
            }
        }
    }
}
