package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_50_SBTest {

    @Test
    public void testLoadClassToFieldAliasNameMapping() throws IOException {
        // -----------------------------------------------------------------
        // Prepare a temporary properties file that mimics the format expected
        // by MetaUtils.loadMapDefinition(String).  The file contains two
        // entries:
        //   1) a valid class (java.lang.String) with two field‑alias pairs
        //   2) a non‑existent class that must be ignored by the method
        // -----------------------------------------------------------------
        File temp = File.createTempFile("fieldAlias", ".properties");
        temp.deleteOnExit();

        try (FileWriter writer = new FileWriter(temp)) {
            // valid entry
            writer.write("java.lang.String=firstName:fn,age:ag\n");
            // invalid entry – class does not exist
            writer.write("com.this.does.NotExist=foo:bar\n");
        }

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        Map<Class<?>, Map<String, String>> result =
                ReadOptionsBuilder.loadClassToFieldAliasNameMapping(temp.getAbsolutePath());

        // -----------------------------------------------------------------
        // Verify that the valid class is present with the correct mappings
        // -----------------------------------------------------------------
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must contain java.lang.String key",
                result.containsKey(String.class));

        Map<String, String> stringMappings = result.get(String.class);
        assertNotNull("Mapping for java.lang.String must not be null", stringMappings);
        assertEquals("Alias for firstName must be 'fn'", "fn", stringMappings.get("firstName"));
        assertEquals("Alias for age must be 'ag'", "ag", stringMappings.get("age"));
        assertEquals("There must be exactly two mappings for java.lang.String",
                2, stringMappings.size());

        // -----------------------------------------------------------------
        // Verify that the non‑existent class entry was ignored
        // -----------------------------------------------------------------
        assertFalse("Result must not contain the non‑existent class",
                result.keySet().stream()
                        .anyMatch(c -> "com.this.does.NotExist".equals(c.getName())));
    }
}
