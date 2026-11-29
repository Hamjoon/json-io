package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.net.URL;
import java.net.URLClassLoader;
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
        // 2. Make the temporary directory part of the thread‑context
        //    class loader so that ReadOptionsBuilder can locate the file
        //    as a resource (the method expects a resource name, not an
        //    absolute file system path).
        // ------------------------------------------------------------
        ClassLoader original = Thread.currentThread().getContextClassLoader();
        URLClassLoader urlCl = new URLClassLoader(
                new URL[]{temp.getParentFile().toURI().toURL()},
                original);
        Thread.currentThread().setContextClassLoader(urlCl);

        try {
            // ------------------------------------------------------------
            // 3. Invoke the method under test, passing only the file name.
            // ------------------------------------------------------------
            Map<Class<?>, Map<String, String>> result =
                    ReadOptionsBuilder.loadClassToFieldAliasNameMapping(temp.getName());

            // ------------------------------------------------------------
            // 4. Verify the returned structure.
            // ------------------------------------------------------------
            assertNotNull("Resulting map must not be null", result);

            Map<String, String> aliasMap = result.get(Sample.class);
            assertNotNull("Alias map for Sample class must be present", aliasMap);
            assertEquals("Alias 'bar' must resolve to field name 'foo'",
                    "foo", aliasMap.get("bar"));
        } finally {
            // Restore the original class loader to avoid side‑effects on other tests.
            Thread.currentThread().setContextClassLoader(original);
        }
    }
}
