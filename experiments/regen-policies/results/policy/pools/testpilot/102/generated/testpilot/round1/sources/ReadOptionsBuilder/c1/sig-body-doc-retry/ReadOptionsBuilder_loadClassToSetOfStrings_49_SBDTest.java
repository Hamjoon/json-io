package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SBDTest {

    /**
     * The {@code ReadOptionsBuilder.loadClassToSetOfStrings(String)} method expects the
     * supplied string to be a *resource* name that can be located via the
     * {@code ClassLoader}.  The original test created a temporary file on the
     * file‑system (e.g. {@code /tmp/...}) which is not on the class‑path, causing
     * an {@code IllegalArgumentException}.  This fixed version writes the temporary
     * definition file into the class‑path root (the directory that backs
     * {@code ClassLoader#getResource("")}) and then loads it by its simple file name.
     */
    @Test
    public void testLoadClassToSetOfStrings() throws IOException, URISyntaxException {
        // -----------------------------------------------------------------
        // 1. Determine a writable location that is on the class‑path.
        //    In a typical Maven/Gradle test run the class‑path root is
        //    <project>/target/test-classes (or build/classes/java/test).
        // -----------------------------------------------------------------
        URI classPathRootUri = getClass().getClassLoader().getResource("").toURI();
        Path classPathRoot = Path.of(classPathRootUri);

        // Use a unique file name to avoid clashes when tests run in parallel.
        Path resourceFile = classPathRoot.resolve("readOptions_test_49.txt");

        try {
            // -----------------------------------------------------------------
            // 2. Write the definition file into the class‑path location.
            // -----------------------------------------------------------------
            String content = ""
                    + "java.lang.String=length,substring\n"
                    + "non.existent.Class=foo,bar\n"
                    + "java.util.List=add,remove,clear\n";
            Files.writeString(resourceFile, content);

            // -----------------------------------------------------------------
            // 3. Invoke the method under test using the *resource* name (not a full path).
            // -----------------------------------------------------------------
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(resourceFile.getFileName().toString());

            // -----------------------------------------------------------------
            // 4. Verify that valid classes are present with the correct sets.
            // -----------------------------------------------------------------
            assertTrue("Result should contain java.lang.String entry", result.containsKey(String.class));
            assertTrue("Result should contain java.util.List entry", result.containsKey(java.util.List.class));

            Set<String> stringSet = result.get(String.class);
            assertEquals("String set size", 2, stringSet.size());
            assertTrue(stringSet.contains("length"));
            assertTrue(stringSet.contains("substring"));

            Set<String> listSet = result.get(java.util.List.class);
            assertEquals("List set size", 3, listSet.size());
            assertTrue(listSet.contains("add"));
            assertTrue(listSet.contains("remove"));
            assertTrue(listSet.contains("clear"));

            // -----------------------------------------------------------------
            // 5. Verify that an unknown class name is ignored (no entry created).
            // -----------------------------------------------------------------
            // The map must not contain a key for the non‑existent class.
            // Since we cannot obtain a Class object for it, we simply ensure the
            // map size equals the number of successfully loaded classes (2).
            assertEquals("Map should contain exactly two entries", 2, result.size());

        } finally {
            // Clean up the temporary resource file.
            Files.deleteIfExists(resourceFile);
        }
    }
}
