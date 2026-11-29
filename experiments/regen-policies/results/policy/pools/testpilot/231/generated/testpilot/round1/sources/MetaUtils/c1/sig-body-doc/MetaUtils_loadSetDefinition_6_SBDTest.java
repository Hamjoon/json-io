package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import org.mockito.MockedStatic;
import java.util.Iterator;
import java.util.Set;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MetaUtils_loadSetDefinition_6_SBDTest {

    @Test
    public void testLoadSetDefinition() {
        // ----- Part 1: normal processing -------------------------------------------------
        // Prepare a fake resource content with comments, blanks and duplicate entries.
        String fakeResource = ""
                + "# This is a comment line\n"
                + "alpha\n"
                + "\n"
                + "beta   \n"
                + "   \n"
                + "# Another comment\n"
                + "alpha\n"          // duplicate, should appear only once
                + "gamma\n";

        // Mock the static method ClassUtilities.loadResourceAsString to return our fake content.
        try (MockedStatic<ClassUtilities> utilities = org.mockito.Mockito.mockStatic(ClassUtilities.class)) {
            utilities.when(() -> ClassUtilities.loadResourceAsString("dummyResource.txt"))
                    .thenReturn(fakeResource);

            // Call the method under test.
            Set<String> result = MetaUtils.loadSetDefinition("dummyResource.txt");

            // Verify the set contains exactly the three non‑comment, non‑blank, unique lines.
            assertEquals("Set should contain three distinct entries", 3, result.size());
            // Verify order is preserved (LinkedHashSet semantics).
            Iterator<String> it = result.iterator();
            assertEquals("First element should be 'alpha'", "alpha", it.next());
            assertEquals("Second element should be 'beta'", "beta", it.next());
            assertEquals("Third element should be 'gamma'", "gamma", it.next());

            // Additional Hamcrest style assertion for readability.
            assertThat(result, contains("alpha", "beta", "gamma"));
        }

        // ----- Part 2: error handling ---------------------------------------------------
        // Mock the static method to throw an exception, simulating a missing resource.
        try (MockedStatic<ClassUtilities> utilities = org.mockito.Mockito.mockStatic(ClassUtilities.class)) {
            utilities.when(() -> ClassUtilities.loadResourceAsString("missing.txt"))
                    .thenThrow(new RuntimeException("resource not found"));

            // The method should translate any exception into an IllegalArgumentException.
            try {
                MetaUtils.loadSetDefinition("missing.txt");
                fail("Expected IllegalArgumentException to be thrown");
            } catch (IllegalArgumentException e) {
                assertThat(e.getMessage(),
                        containsString("Error reading in missing.txt"));
            }
        }
    }
}
