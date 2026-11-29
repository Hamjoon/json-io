package com.cedarsoftware.io;

import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Iterator;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

/**
 * Fixed test for {@link MetaUtils#loadSetDefinition(String)}.
 *
 * The original test failed because {@code MetaUtils.loadSetDefinition} internally
 * calls an overload of {@code loadResourceAsString} that also receives a {@code Class}
 * argument.  Only the single‑argument overload was mocked, so the real method was
 * executed and returned an empty set.  The fix mocks both overloads, ensuring
 * the supplied fake content is used regardless of which overload the production
 * code invokes.
 */
public class MetaUtils_loadSetDefinition_23_SBDTest {

    @Test
    public void testLoadSetDefinition() {
        // Simulated resource content: comments, blank lines and valid entries
        String fakeContent = "# this is a comment\n" +
                             "value1\n" +
                             "\n" +
                             "value2\n" +
                             "   \n" +
                             "# another comment\n" +
                             "value3\n";

        // Mock the static calls to MetaUtils.loadResourceAsString so we don't need an actual file.
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            // The production code may call either overload – mock both.
            mocked.when(() -> MetaUtils.loadResourceAsString(anyString()))
                  .thenReturn(fakeContent);
            mocked.when(() -> MetaUtils.loadResourceAsString(anyString(), any(Class.class)))
                  .thenReturn(fakeContent);

            // Call the method under test.
            Set<String> result = MetaUtils.loadSetDefinition("dummyResourceName");

            // Verify the set contains exactly the three non‑comment, non‑blank lines.
            assertEquals("Expected three entries after filtering", 3, result.size());

            // Verify order is preserved (LinkedHashSet semantics).
            Iterator<String> it = result.iterator();
            assertEquals("value1", it.next());
            assertEquals("value2", it.next());
            assertEquals("value3", it.next());
        }
    }
}
