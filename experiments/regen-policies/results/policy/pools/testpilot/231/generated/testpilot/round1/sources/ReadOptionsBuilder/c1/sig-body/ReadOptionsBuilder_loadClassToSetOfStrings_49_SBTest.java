package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SBTest {

    @Test
    public void testLoadClassToSetOfStrings() throws Exception {
        // -----------------------------------------------------------------
        // 1) Create a temporary properties‑style file that the method can read.
        // -----------------------------------------------------------------
        Path tempFile = Files.createTempFile("readoptionsbuilder-test", ".properties");
        try (BufferedWriter bw = Files.newBufferedWriter(tempFile)) {
            // valid class entries
            bw.write("java.lang.String=alpha,beta");
            bw.newLine();
            bw.write("java.util.List=one,two,three");
            bw.newLine();
            // an entry whose class cannot be loaded – should be ignored
            bw.write("non.existent.Class=ignored");
            bw.newLine();
        }

        // ---------------------------------------------------------------
        // 2) Invoke the method under test.
        // ---------------------------------------------------------------
        Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(tempFile.toString());

        // ---------------------------------------------------------------
        // 3) Verify that the map contains the expected keys and values.
        // ---------------------------------------------------------------
        // a) The map must contain entries for the two real classes.
        assertTrue("Result should contain java.lang.String key", result.containsKey(String.class));
        assertTrue("Result should contain java.util.List key", result.containsKey(List.class));

        // b) The associated sets must contain the exact strings from the file.
        Set<String> stringSet = result.get(String.class);
        assertEquals("String set size", 2, stringSet.size());
        assertThat(stringSet, org.hamcrest.Matchers.containsInAnyOrder("alpha", "beta"));

        Set<String> listSet = result.get(List.class);
        assertEquals("List set size", 3, listSet.size());
        assertThat(listSet, org.hamcrest.Matchers.containsInAnyOrder("one", "two", "three"));

        // c) The entry with a non‑existent class must be absent.
        for (Class<?> key : result.keySet()) {
            assertNotEquals("non.existent.Class must not appear as a key", "non.existent.Class", key.getName());
        }

        // ---------------------------------------------------------------
        // 4) Clean up the temporary file.
        // ---------------------------------------------------------------
        Files.deleteIfExists(tempFile);
    }
}
