package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Map;
import java.util.Set;

/**
 * Tests for the {@code ReadOptionsBuilder.loadClassToSetOfStrings(String)} method.
 */
public class ReadOptionsBuilder_loadClassToSetOfStrings_49_SBTest {

    @Test
    public void testLoadClassToSetOfStrings() throws IOException {
        // Create a temporary definition file.
        File temp = File.createTempFile("readOptionsDef", ".txt");
        try {
            // Write class‑to‑string mappings. Include an invalid class name to verify it is ignored.
            String content = ""
                    + "java.lang.String=alpha,beta\n"
                    + "java.util.ArrayList=one,two,three\n"
                    + "non.existent.Class=ignored\n";
            Files.write(temp.toPath(), content.getBytes());

            // Invoke the method under test.
            Map<Class<?>, Set<String>> result = ReadOptionsBuilder.loadClassToSetOfStrings(temp.getAbsolutePath());

            // Verify that only the two valid classes are present.
            assertEquals("Result map should contain exactly two entries", 2, result.size());

            // Verify the Set for java.lang.String.
            Set<String> stringSet = result.get(String.class);
            assertNotNull("String class entry should be present", stringSet);
            assertThat(stringSet, Matchers.containsInAnyOrder("alpha", "beta"));

            // Verify the Set for java.util.ArrayList.
            Set<String> listSet = result.get(java.util.ArrayList.class);
            assertNotNull("ArrayList class entry should be present", listSet);
            assertThat(listSet, Matchers.containsInAnyOrder("one", "two", "three"));

            // Ensure the invalid class name was ignored.
            assertFalse("Result map must not contain the invalid class",
                    result.keySet().stream().anyMatch(c -> c.getName().equals("non.existent.Class")));
        } finally {
            // Clean up the temporary file.
            temp.delete();
        }
    }
}
