package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Iterator;
import java.util.Set;

public class MetaUtils_loadSetDefinition_6_SBDTest {

    @Test
    public void testLoadSetDefinition() {
        // Arrange – prepare a fake resource content
        final String resourceName = "dummy-resource.txt";
        final String fakeFileContent =
                "# this is a comment line\n" +
                "value1\n" +
                "\n" +                     // blank line should be ignored
                "value2\n" +
                "   value3   \n" +         // leading/trailing spaces should be trimmed
                "# another comment\n";

        // Mock the static call to ClassUtilities.loadResourceAsString(...)
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            mocked.when(() -> ClassUtilities.loadResourceAsString(resourceName))
                  .thenReturn(fakeFileContent);

            // Act – invoke the method under test
            Set<String> result = MetaUtils.loadSetDefinition(resourceName);

            // Assert – verify the set contains the expected trimmed values in insertion order
            assertEquals("Expected exactly three entries", 3, result.size());

            Iterator<String> it = result.iterator();
            assertEquals("value1", it.next());
            assertEquals("value2", it.next());
            assertEquals("value3", it.next());
        }
    }
}
