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
        final String resName = "dummy/resource.txt";
        final String fileContents = "# this is a comment\n" +
                                    "\n" +
                                    "value1\n" +
                                    "  value2  \n" +
                                    "# another comment line\n" +
                                    "value3\n";

        // Mock the static ClassUtilities.loadResourceAsString method
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            // ---- Successful load scenario ----
            mocked.when(() -> ClassUtilities.loadResourceAsString(resName)).thenReturn(fileContents);

            Set<String> result = MetaUtils.loadSetDefinition(resName);

            // Verify that blank lines and comment lines are ignored and order is preserved
            assertEquals(3, result.size());
            assertThat(result, contains("value1", "value2", "value3"));

            // ---- Exception scenario ----
            mocked.reset(); // clear previous stubbing
            mocked.when(() -> ClassUtilities.loadResourceAsString(resName))
                  .thenThrow(new RuntimeException("simulated I/O failure"));

            try {
                MetaUtils.loadSetDefinition(resName);
                fail("Expected IllegalArgumentException to be thrown when resource loading fails");
            } catch (IllegalArgumentException e) {
                // The exception message should contain the resource name
                assertThat(e.getMessage(), containsString(resName));
            }
        }
    }
}
