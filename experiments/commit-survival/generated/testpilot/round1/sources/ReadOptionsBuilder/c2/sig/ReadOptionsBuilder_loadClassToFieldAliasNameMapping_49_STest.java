package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_49_STest {

    @Test
    public void testLoadClassToFieldAliasNameMapping() throws IOException {
        // Prepare a temporary JSON file that contains a simple class‑to‑field‑alias mapping.
        // The JSON format expected by ReadOptionsBuilder is:
        // {
        //   "fully.qualified.ClassName": {
        //       "originalFieldName": "aliasName"
        //   }
        // }
        String json = "{\n" +
                      "  \"java.lang.String\": {\n" +
                      "    \"length\": \"len\"\n" +
                      "  }\n" +
                      "}";

        Path tempFile = Files.createTempFile("fieldAlias", ".json");
        try {
            Files.writeString(tempFile, json);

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
