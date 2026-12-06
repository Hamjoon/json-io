package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.File;
import java.io.PrintWriter;
import java.net.URL;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SDTest {

    @Test
    public void testLoadClassToSetOfStrings() throws Exception {
        // Determine the package path on the class‑path (e.g. target/test-classes/com/cedarsoftware/io/)
        URL packageUrl = ReadOptionsBuilder_loadClassToSetOfStrings_49_SDTest.class.getResource("");
        assertNotNull("Package URL should not be null", packageUrl);
        File packageDir = new File(packageUrl.toURI());
        assertTrue("Package directory must exist", packageDir.isDirectory());

        // Create a temporary resource file inside that directory so it is on the class‑path
        File resourceFile = File.createTempFile("readoptions", ".txt", packageDir);
        // Ensure the file is removed after the test
        resourceFile.deleteOnExit();

        // Write the expected content
        try (PrintWriter out = new PrintWriter(resourceFile)) {
            out.println("java.lang.String=alpha,beta,gamma");
            out.println("java.util.List=one,two");
            out.println("# a comment line that should be ignored");
            out.println("   "); // blank line
        }

        // Build the resource name relative to the class‑path root (e.g. com/cedarsoftware/io/<filename>)
        String resourceName = "com/cedarsoftware/io/" + resourceFile.getName();

        // Invoke the method under test
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(resourceName);

        // Verify that both classes are present
        assertEquals("Map should contain exactly 2 entries", 2, result.size());

        // Verify the Set for java.lang.String
        Set<String> stringSet = result.get(String.class);
        assertNotNull("String class entry should not be null", stringSet);
        assertEquals("String set should contain 3 elements", 3, stringSet.size());
        assertTrue(stringSet.contains("alpha"));
        assertTrue(stringSet.contains("beta"));
        assertTrue(stringSet.contains("gamma"));

        // Verify the Set for java.util.List
        Set<String> listSet = result.get(java.util.List.class);
        assertNotNull("List class entry should not be null", listSet);
        assertEquals("List set should contain 2 elements", 2, listSet.size());
        assertTrue(listSet.contains("one"));
        assertTrue(listSet.contains("two"));
    }
}
