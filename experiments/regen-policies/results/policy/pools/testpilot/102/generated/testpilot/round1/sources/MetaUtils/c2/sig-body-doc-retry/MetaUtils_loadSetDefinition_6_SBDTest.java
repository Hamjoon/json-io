package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.ClassUtilities;          // added import
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Iterator;
import java.util.Set;
import java.io.IOException;

public class MetaUtils_loadSetDefinition_6_SBDTest {

    @Test
    public void testLoadSetDefinition() {
        // ----- Successful load -------------------------------------------------
        String resourceContent =
                "# This is a comment line\n" +
                "valueOne\n" +
                "\n" +                     // blank line should be ignored
                "valueTwo   \n" +          // trailing spaces are trimmed
                "   # another comment\n" + // comment after spaces
                "valueThree\n";

        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            // Mock the static call to return our prepared string
            mocked.when(() -> ClassUtilities.loadResourceAsString("testResource.txt"))
                  .thenReturn(resourceContent);

            Set<String> result = MetaUtils.loadSetDefinition("testResource.txt");

            // Verify that the set contains exactly the three non‑comment, non‑blank lines
            assertEquals("Expected three entries in the set", 3, result.size());

            // Verify order is preserved (LinkedHashSet semantics)
            Iterator<String> it = result.iterator();
            assertEquals("valueOne", it.next());
            assertEquals("valueTwo", it.next());
            assertEquals("valueThree", it.next());
        }

        // ----- Error handling ---------------------------------------------------
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            // Simulate an exception while loading the resource
            mocked.when(() -> ClassUtilities.loadResourceAsString("missing.txt"))
                  .thenThrow(new IOException("resource not found"));

            try {
                MetaUtils.loadSetDefinition("missing.txt");
                fail("Expected IllegalArgumentException to be thrown when resource loading fails");
            } catch (IllegalArgumentException e) {
                // Verify that the exception message contains the resource name
                assertTrue(e.getMessage().contains("missing.txt"));
            }
        }
    }
}
