package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToFieldAliasNameMapping_50_STest {

    // Simple class used for the alias mapping test
    public static class SampleClass {
        public String original;
    }

    /**
     * The {@code loadClassToFieldAliasNameMapping} method expects the supplied path to be a
     * *resource* that can be located via the context class loader (i.e. a file that lives in the
     * test‑resources folder).  The original test created a temporary file on the file system and
     * passed its absolute path, which caused the method to throw an {@code IllegalArgumentException}
     * because the file could not be found as a class‑path resource.
     *
     * <p>This fixed test writes the mapping file directly into the test class‑path (the directory
     * that contains the compiled test classes).  The file is then referenced by its simple name,
     * which the class loader can locate.  After the assertion the temporary resource file is
     * deleted.</p>
     */
    @Test
    public void testLoadClassToFieldAliasNameMapping() throws IOException, URISyntaxException {
        // Determine the root of the test class‑path (e.g. target/test-classes)
        File classPathRoot = new File(
                ReadOptionsBuilder_loadClassToFieldAliasNameMapping_50_STest.class
                        .getProtectionDomain()
                        .getCodeSource()
                        .getLocation()
                        .toURI());

        // Create the temporary resource file inside that directory
        File resourceFile = new File(classPathRoot, "aliasMapping.txt");
        try {
            // Write a single mapping line:
            // fully‑qualified class name : aliasName = actualFieldName
            String mappingLine = SampleClass.class.getName() + ":alias=original";
            try (FileWriter writer = new FileWriter(resourceFile)) {
                writer.write(mappingLine);
                writer.flush();
            }

            // Invoke the method under test using the resource name (not an absolute path)
            Map<Class<?>, Map<String, String>> result =
                    ReadOptionsBuilder.loadClassToFieldAliasNameMapping("aliasMapping.txt");

            // Verify the result is not null and contains the expected entries
            assertNotNull("Resulting map should not be null", result);
            assertTrue("Result should contain SampleClass as a key", result.containsKey(SampleClass.class));

            Map<String, String> fieldMap = result.get(SampleClass.class);
            assertNotNull("Field map for SampleClass should not be null", fieldMap);
            assertEquals("Alias 'alias' should map to field name 'original'",
                    "original", fieldMap.get("alias"));
        } finally {
            // Clean up the temporary resource file
            if (resourceFile.exists()) {
                //noinspection ResultOfMethodCallIgnored
                resourceFile.delete();
            }
        }
    }
}
