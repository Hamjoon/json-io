package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Map;

public class MetaUtils_loadMapDefinition_22_SBTest {

    @Test
    public void testLoadMapDefinition() {
        // Prepare a fake resource content with comments, blank lines and various spacing.
        String fakeContent = "# this is a comment line\n" +
                             "key1 = value1\n" +
                             "   key2= value2   \n" +
                             "\n" +                     // blank line should be ignored
                             "key3=value3\n";

        // Mock the static methods of MetaUtils.
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            // When loadResourceAsString is called with the given name, return the fake content.
            mocked.when(() -> MetaUtils.loadResourceAsString("test.properties"))
                  .thenReturn(fakeContent);

            // For loadMapDefinition we want the real implementation to be executed.
            mocked.when(() -> MetaUtils.loadMapDefinition(Mockito.anyString()))
                  .thenCallRealMethod();

            // Invoke the method under test.
            Map<String, String> result = MetaUtils.loadMapDefinition("test.properties");

            // Verify the map contains exactly the expected entries, trimmed correctly.
            assertEquals("Map should contain three entries", 3, result.size());
            assertThat(result, Matchers.hasEntry("key1", "value1"));
            assertThat(result, Matchers.hasEntry("key2", "value2"));
            assertThat(result, Matchers.hasEntry("key3", "value3"));
        }
    }
}
