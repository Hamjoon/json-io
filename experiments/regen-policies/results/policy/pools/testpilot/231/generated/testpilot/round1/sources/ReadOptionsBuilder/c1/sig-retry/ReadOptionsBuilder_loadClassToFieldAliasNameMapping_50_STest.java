package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_50_STest {

    @Test
    public void testLoadClassToFieldAliasNameMapping() throws IOException {
        // -----------------------------------------------------------------
        // 1) Create a temporary file that contains a simple alias mapping.
        //    The format expected by ReadOptionsBuilder is:
        //        fully.qualified.ClassName.fieldAlias=realFieldName
        // -----------------------------------------------------------------
        File temp = File.createTempFile("fieldAlias", ".txt");
        temp.deleteOnExit();

        // Mapping: java.lang.String -> { "len" : "length" }
        String mapping = "java.lang.String.len=length";

        try (FileWriter writer = new FileWriter(temp)) {
            writer.write(mapping);
        }

        // -----------------------------------------------------------------
        // 2) Invoke the method under test.
        // -----------------------------------------------------------------
        Map<Class<?>, Map<String, String>> result =
                ReadOptionsBuilder.loadClassToFieldAliasNameMapping(temp.getAbsolutePath());

        // -----------------------------------------------------------------
        // 3) Verify the result.
        // -----------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must contain entry for java.lang.String",
                result.containsKey(String.class));

        Map<String, String> aliasMap = result.get(String.class);
        assertNotNull("Alias map for String must not be null", aliasMap);
        assertEquals("Alias map must contain exactly one entry", 1, aliasMap.size());
        assertEquals("Alias 'len' must map to field 'length'",
                "length", aliasMap.get("len"));
    }
}
