package com.cedarsoftware.io;

import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_49_STest {

    @Test
    public void testLoadClassToFieldAliasNameMapping() throws IOException {
        // The ReadOptionsBuilder expects a simple properties‑style file where each line
        // contains two strings separated by '=', e.g.:
        //   fully.qualified.ClassName.fieldName=aliasName
        // Blank lines and lines starting with '#' are ignored.
        String fileContent = "java.lang.String.length=len";

        Path tempFile = Files.createTempFile("fieldAlias", ".txt");
        try {
            Files.writeString(tempFile, fileContent);

            // Invoke the method under test.
            Map<Class<?>, Map<String, String>> result =
                    ReadOptionsBuilder.loadClassToFieldAliasNameMapping(tempFile.toString());

            // Verify that the map is not null and contains the expected entry.
            assertNotNull("Resulting map should not be null", result);
            assertTrue("Result should contain java.lang.String.class as a key",
                    result.containsKey(String.class));

            Map<String, String> innerMap = result.get(String.class);
            assertNotNull("Inner map for java.lang.String should not be null", innerMap);
            assertEquals("Alias for field 'length' should be 'len'",
                    "len", innerMap.get("length"));
        } finally {
            // Clean up the temporary file.
            Files.deleteIfExists(tempFile);
        }
    }
}
