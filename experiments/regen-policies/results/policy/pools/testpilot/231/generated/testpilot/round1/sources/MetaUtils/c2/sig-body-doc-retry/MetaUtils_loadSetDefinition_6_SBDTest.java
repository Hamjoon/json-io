package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.ClassUtilities;          // <-- added import
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.Set;
import java.util.LinkedHashSet;
import java.io.IOException;

public class MetaUtils_loadSetDefinition_6_SBDTest {

    @Test
    public void testLoadSetDefinition() {
        // ----- Successful load -------------------------------------------------
        String resourceName = "dummyResource.txt";
        String fileContents =
                "# This is a comment line\n" +
                "\n" +
                "value1\n" +
                "value2   \n" +
                "   value3   \n" +
                "# Another comment\n" +
                "\n";

        // Mock the static ClassUtilities.loadResourceAsString method
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            mocked.when(() -> ClassUtilities.loadResourceAsString(resourceName))
                  .thenReturn(fileContents);

            Set<String> result = MetaUtils.loadSetDefinition(resourceName);

            // Expected order is insertion order (LinkedHashSet)
            Set<String> expected = new LinkedHashSet<>();
            expected.add("value1");
            expected.add("value2");
            expected.add("value3");

            assertEquals("The set should contain only the non‑comment, non‑blank trimmed lines in order",
                    expected, result);
        }

        // ----- Failure path (exception from ClassUtilities) --------------------
        String badResource = "badResource.txt";

        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            mocked.when(() -> ClassUtilities.loadResourceAsString(badResource))
                  .thenThrow(new IOException("simulated I/O error"));

            try {
                MetaUtils.loadSetDefinition(badResource);
                fail("Expected IllegalArgumentException when ClassUtilities throws an exception");
            } catch (IllegalArgumentException e) {
                assertTrue("Exception message should contain the resource name",
                        e.getMessage().contains(badResource));
            }
        }
    }
}
