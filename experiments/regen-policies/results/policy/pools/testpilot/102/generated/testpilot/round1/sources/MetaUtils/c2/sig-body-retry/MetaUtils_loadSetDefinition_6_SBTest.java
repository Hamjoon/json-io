package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.ClassUtilities;   // added import for ClassUtilities
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.Set;

public class MetaUtils_loadSetDefinition_6_SBTest {

    @Test
    public void testLoadSetDefinition() {
        // ---------- Successful load ----------
        try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
            String resourceName = "dummy.txt";
            String fileContents = "# this is a comment\n" +
                                  "value1\n" +
                                  "\n" +
                                  "   value2   \n" +
                                  "value3\n" +
                                  "# another comment\n";

            utilities.when(() -> ClassUtilities.loadResourceAsString(resourceName))
                     .thenReturn(fileContents);

            Set<String> result = MetaUtils.loadSetDefinition(resourceName);

            // Verify that blank lines and comments are ignored and order is preserved
            assertEquals(3, result.size());
            assertThat(result, Matchers.contains("value1", "value2", "value3"));
        }

        // ---------- Exception handling ----------
        try (MockedStatic<ClassUtilities> utilities = Mockito.mockStatic(ClassUtilities.class)) {
            String badResource = "missing.txt";
            utilities.when(() -> ClassUtilities.loadResourceAsString(badResource))
                     .thenThrow(new RuntimeException("not found"));

            try {
                MetaUtils.loadSetDefinition(badResource);
                fail("Expected IllegalArgumentException to be thrown");
            } catch (IllegalArgumentException e) {
                assertThat(e.getMessage(),
                           Matchers.containsString("Error reading in " + badResource));
            }
        }
    }
}
