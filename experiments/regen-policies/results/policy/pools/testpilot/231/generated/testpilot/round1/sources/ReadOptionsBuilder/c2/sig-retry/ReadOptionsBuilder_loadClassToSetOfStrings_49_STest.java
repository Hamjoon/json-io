package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_STest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException, URISyntaxException {
        /*
         * ReadOptionsBuilder.loadClassToSetOfStrings(String) expects the argument to be a
         * *resource* name that can be located via the context class‑loader.  The file must
         * therefore live somewhere on the runtime class‑path (e.g. the test‑resources
         * directory).  To keep the test self‑contained we create the temporary file
         * directly inside the class‑path root that the test class loader uses.
         *
         * The expected file format is:
         *      fully.qualified.ClassName=comma,separated,values
         * Lines starting with ‘#’ or blank lines are ignored.
         */
        // Resolve the root of the class‑path (e.g. target/test-classes)
        URI classPathRootUri = getClass().getClassLoader().getResource("").toURI();
        Path classPathRoot = Paths.get(classPathRootUri);

        // Create a temporary file *inside* the class‑path root
        Path tempFile = Files.createTempFile(classPathRoot, "readoptions", ".txt");
        try {
            // Write the content using the required “=“ separator
            String content = ""
                    + "java.lang.String=alpha,beta,gamma\n"
                    + "java.util.List=delta,epsilon\n";
            Files.writeString(tempFile, content);

            // The method expects a resource name, not an absolute file system path.
            // The resource name is the relative path from the class‑path root.
            String resourceName = classPathRoot.relativize(tempFile).toString().replace('\\', '/');

            // Invoke the method under test
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(resourceName);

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
