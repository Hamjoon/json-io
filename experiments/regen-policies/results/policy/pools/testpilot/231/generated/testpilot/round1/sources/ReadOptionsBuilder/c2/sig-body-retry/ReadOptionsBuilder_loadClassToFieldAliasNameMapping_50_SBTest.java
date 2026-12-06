package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_50_SBTest {

    @Test
    public void testLoadClassToFieldAliasNameMapping() throws IOException, URISyntaxException {
        /*
         * The implementation of ReadOptionsBuilder.loadClassToFieldAliasNameMapping(String)
         * expects the supplied string to be a *resource* name that can be located via the
         * context class loader (i.e. it looks for the file on the class‑path, not an
         * arbitrary file system path).  To make the test work we therefore create the
         * temporary properties file inside the directory that holds the compiled test
         * classes – this directory is automatically on the class‑path when the tests run.
         */

        // -----------------------------------------------------------------
        // Determine the directory that corresponds to the package of this test
        // -----------------------------------------------------------------
        File packageDir = new File(
                ReadOptionsBuilder_loadClassToFieldAliasNameMapping_50_SBTest.class
                        .getResource("")
                        .toURI());

        // -----------------------------------------------------------------
        // Create a temporary properties file inside that directory
        // -----------------------------------------------------------------
        File temp = File.createTempFile("fieldAlias", ".properties", packageDir);
        temp.deleteOnExit();

        // -----------------------------------------------------------------
        // Write the expected content
        // -----------------------------------------------------------------
        try (FileWriter writer = new FileWriter(temp)) {
            // valid entry
            writer.write("java.lang.String=firstName:fn,age:ag\n");
            // invalid entry – class does not exist (should be ignored)
            writer.write("com.this.does.NotExist=foo:bar\n");
        }

        // -----------------------------------------------------------------
        // The method expects only the *resource* name, not an absolute path.
        // The resource name is the file name relative to the class‑path root.
        // -----------------------------------------------------------------
        String resourceName = temp.getName(); // e.g. fieldAlias1234567890.properties

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        Map<Class<?>, Map<String, String>> result =
                ReadOptionsBuilder.loadClassToFieldAliasNameMapping(resourceName);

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
