package com.cedarsoftware.io;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Iterator;
import java.util.Set;

import static org.junit.Assert.*;

public class MetaUtils_loadSetDefinition_23_SBTest {

    @Test
    public void testLoadSetDefinition() {
        // Resource content that contains comments, blank lines and three valid entries.
        final String resourceContent = "# this is a comment\n" +
                                       "first\n" +
                                       "\n" +
                                       "second\n" +
                                       "# another comment line\n" +
                                       "third\n";

        // Mock all static overloads of MetaUtils.loadResourceAsString that MetaUtils.loadSetDefinition might call.
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {

            // Successful load scenario – return the prepared content for the good resource.
            mocked.when(() -> MetaUtils.loadResourceAsString("goodResource"))
                  .thenReturn(resourceContent);
            // Some versions of MetaUtils call the two‑argument overload (resource name + ClassLoader).
            mocked.when(() -> MetaUtils.loadResourceAsString(Mockito.eq("goodResource"), Mockito.any()))
                  .thenReturn(resourceContent);

            // Invoke the method under test.
            Set<String> result = MetaUtils.loadSetDefinition("goodResource");

            // Verify that exactly three entries are present.
            assertEquals("Set should contain three elements", 3, result.size());

            // Verify that the order is the same as the file (LinkedHashSet semantics).
            Iterator<String> it = result.iterator();
            assertEquals("first", it.next());
            assertEquals("second", it.next());
            assertEquals("third", it.next());

            // Failure scenario – make the static method throw an exception for a bad resource.
            mocked.when(() -> MetaUtils.loadResourceAsString("badResource"))
                  .thenThrow(new RuntimeException("IO failure"));
            mocked.when(() -> MetaUtils.loadResourceAsString(Mockito.eq("badResource"), Mockito.any()))
                  .thenThrow(new RuntimeException("IO failure"));

            try {
                MetaUtils.loadSetDefinition("badResource");
                fail("Expected JsonIoException to be thrown");
            } catch (JsonIoException e) {
                // Expected – ensure the message mentions the resource name.
                assertTrue(e.getMessage().contains("badResource"));
            }
        }
    }
}
