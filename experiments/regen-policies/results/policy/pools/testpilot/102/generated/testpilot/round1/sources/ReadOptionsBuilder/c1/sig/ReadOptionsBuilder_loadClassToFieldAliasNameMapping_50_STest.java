package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_50_STest {

    /** Simple class used for the alias‑mapping test. */
    public static class Sample {
        public int foo;
    }

    @Test
    public void testLoadClassToFieldAliasNameMapping() throws Exception {
        // ------------------------------------------------------------
        // 1. Create a temporary file that contains a single alias mapping
        //    for the Sample class: alias "bar" should map to the real
        //    field name "foo".
        // ------------------------------------------------------------
        File temp = File.createTempFile("aliasMapping", ".txt");
        temp.deleteOnExit();

        String className = Sample.class.getName();               // e.g. com.cedarsoftware.io.ReadOptionsBuilder_loadClassToFieldAliasNameMapping_50_STest$Sample
        String line = className + ":bar=foo";                    // format expected by the builder
        try (FileWriter writer = new FileWriter(temp)) {
            writer.write(line);
        }

        // ------------------------------------------------------------
        // 2. Invoke the method under test.
        // ------------------------------------------------------------
        Map<Class<?>, Map<String, String>> result =
                ReadOptionsBuilder.loadClassToFieldAliasNameMapping(temp.getAbsolutePath());

        // ------------------------------------------------------------
        // 3. Verify the returned structure.
        // ------------------------------------------------------------
        assertNotNull("Resulting map must not be null", result);

        Map<String, String> aliasMap = result.get(Sample.class);
        assertNotNull("Alias map for Sample class must be present", aliasMap);
        assertEquals("Alias 'bar' must resolve to field name 'foo'",
                "foo", aliasMap.get("bar"));
    }
}
