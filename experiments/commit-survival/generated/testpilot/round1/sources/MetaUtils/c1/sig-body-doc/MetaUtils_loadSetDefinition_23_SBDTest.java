package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.MockedStatic;

import java.util.Iterator;
import java.util.Set;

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

        // Mock the static call to MetaUtils.loadResourceAsString so we don't need an actual file
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            mocked.when(() -> MetaUtils.loadResourceAsString(Mockito.anyString()))
                  .thenReturn(fakeContent);

            // Call the method under test
            Set<String> result = MetaUtils.loadSetDefinition("dummyResourceName");

            // Verify the set contains exactly the three non‑comment, non‑blank lines
            assertEquals("Expected three entries after filtering", 3, result.size());

            // Verify order is preserved (LinkedHashSet semantics)
            Iterator<String> it = result.iterator();
            assertEquals("value1", it.next());
            assertEquals("value2", it.next());
            assertEquals("value3", it.next());
        }
    }
}
