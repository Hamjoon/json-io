package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Set;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class MetaUtils_loadSetDefinition_6_SBTest {

    @Test
    public void testLoadSetDefinition() {
        // ---------- Successful parsing ----------
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            String resourceContent = "# this is a comment\n" +
                    "\n" +
                    "value1\n" +
                    "  value2  \n" +
                    "# another comment line\n" +
                    "value3\n";
            mocked.when(() -> ClassUtilities.loadResourceAsString("dummyResource"))
                  .thenReturn(resourceContent);

            Set<String> result = MetaUtils.loadSetDefinition("dummyResource");

            // Verify that blank lines and comment lines are ignored and order is preserved
            assertEquals(3, result.size());
            assertThat(result, contains("value1", "value2", "value3"));
        }

        // ---------- Exception handling ----------
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            mocked.when(() -> ClassUtilities.loadResourceAsString("missingResource"))
                  .thenThrow(new RuntimeException("simulated I/O failure"));

            try {
                MetaUtils.loadSetDefinition("missingResource");
                fail("Expected IllegalArgumentException to be thrown");
            } catch (IllegalArgumentException e) {
                // The exception message should contain the resource name
                assertThat(e.getMessage(), containsString("Error reading in missingResource"));
            }
        }
    }
}
