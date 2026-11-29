package com.cedarsoftware.io;

import org.junit.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_STest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException, URISyntaxException {
        // -----------------------------------------------------------------
        // 1️⃣  Prepare the content that the library expects:
        //     fully.qualified.ClassName=comma,separated,values
        // -----------------------------------------------------------------
        String content = ""
                + "java.lang.String=foo, bar ,baz\n"
                + "java.util.ArrayList=qux\n";

        // -----------------------------------------------------------------
        // 2️⃣  Determine a location that is on the test class‑path.
        //     In a typical Maven/Gradle test run this is the directory that
        //     contains the compiled test classes (e.g. target/test-classes).
        // -----------------------------------------------------------------
        Path classPathRoot = Path.of(
                this.getClass()
                    .getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI());

        // -----------------------------------------------------------------
        // 3️⃣  Write the temporary resource file into that directory.
        //     The library will look for the file via ClassLoader#getResource.
        // -----------------------------------------------------------------
        Path resourceFile = classPathRoot.resolve("readoptionsbuilder-test.txt");
        Files.writeString(resourceFile, content);

        try {
            // -----------------------------------------------------------------
            // 4️⃣  Call the method under test.  The argument is the *resource*
            //     name, not a file‑system path.
            // -----------------------------------------------------------------
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings("readoptionsbuilder-test.txt");

            // -----------------------------------------------------------------
            // 5️⃣  Verify the map contents.
            // -----------------------------------------------------------------
            assertNotNull("Result map should not be null", result);
            assertEquals("Map should contain exactly 2 entries", 2, result.size());

            // ---- java.lang.String -------------------------------------------------
            Set<String> stringSet = result.get(String.class);
            assertNotNull("String class entry should exist", stringSet);
            assertEquals("String class should have 3 values", 3, stringSet.size());
            assertTrue(stringSet.contains("foo"));
            assertTrue(stringSet.contains("bar"));
            assertTrue(stringSet.contains("baz"));

            // ---- java.util.ArrayList ---------------------------------------------
            Set<String> listSet = result.get(java.util.ArrayList.class);
            assertNotNull("ArrayList class entry should exist", listSet);
            assertEquals("ArrayList class should have 1 value", 1, listSet.size());
            assertTrue(listSet.contains("qux"));
        } finally {
            // -----------------------------------------------------------------
            // 6️⃣  Clean up the temporary resource file.
            // -----------------------------------------------------------------
            Files.deleteIfExists(resourceFile);
        }
    }
}
