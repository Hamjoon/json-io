package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.Iterator;
import java.util.Set;

public class MetaUtils_loadSetDefinition_23_SBTest {

    @Test
    public void testLoadSetDefinition() {
        // Prepare a resource content with comments, blank lines and normal entries.
        String resourceContent = "# this is a comment\n" +
                                 "first\n" +
                                 "\n" +
                                 "second\n" +
                                 "# another comment line\n" +
                                 "third\n";

        // Mock the static method MetaUtils.loadResourceAsString
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            // Successful load scenario
            mocked.when(() -> MetaUtils.loadResourceAsString("goodResource"))
                  .thenReturn(resourceContent);

            Set<String> result = MetaUtils.loadSetDefinition("goodResource");

            // Verify that the set contains exactly the three non‑comment, non‑blank lines
            assertEquals("Set should contain three elements", 3, result.size());

            // Verify order is preserved (LinkedHashSet semantics)
            Iterator<String> it = result.iterator();
            assertEquals("first", it.next());
            assertEquals("second", it.next());
            assertEquals("third", it.next());

            // Failure scenario: loadResourceAsString throws an exception
            mocked.when(() -> MetaUtils.loadResourceAsString("badResource"))
                  .thenThrow(new RuntimeException("IO failure"));

            try {
                MetaUtils.loadSetDefinition("badResource");
                fail("Expected JsonIoException to be thrown");
            } catch (JsonIoException e) {
                // Expected exception – verify message contains the resource name
                assertTrue(e.getMessage().contains("badResource"));
            }
        }
    }
}
