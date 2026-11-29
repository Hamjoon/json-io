package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.ClassUtilities;          // <-- added import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.Set;

/**
 * Tests for {@link MetaUtils#loadSetDefinition(String)}.
 */
public class MetaUtils_loadSetDefinition_6_SBTest {

    @Test
    public void testLoadSetDefinition() {
        // Arrange – a fake resource name and its contents.
        String resName = "dummy-resource.txt";
        String fileContent = "# This is a comment line\n" +
                             "value1\n" +
                             "\n" +
                             "   value2   \n" +
                             "value3\n" +
                             "# Another comment\n";

        // Mock the static call to ClassUtilities.loadResourceAsString(...)
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            mocked.when(() -> ClassUtilities.loadResourceAsString(resName))
                  .thenReturn(fileContent);

            // Act – invoke the method under test.
            Set<String> result = MetaUtils.loadSetDefinition(resName);

            // Assert – verify that comments and blank lines are ignored,
            // values are trimmed, and insertion order is preserved.
            assertEquals("Expected three entries after filtering", 3, result.size());
            assertThat("Order and content must match expected values",
                       result,
                       Matchers.contains("value1", "value2", "value3"));
        }
    }
}
