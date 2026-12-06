package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.contains;

public class MetaUtils_loadMapDefinition_22_SBDTest {

    @Test
    public void testLoadMapDefinition() {
        // Arrange – the name of the (non‑existent) resource and the fake file contents.
        String resourceName = "dummy.properties";
        String fileContents = ""
                + "# This is a comment line and should be ignored\n"
                + "\n"
                + " key1 = value1 \n"
                + "key2= value2\n"
                + "key3 =value3\n"
                + "   # another comment that must be ignored\n"
                + "key4= value with spaces   \n";

        // Mock the static methods of MetaUtils.
        try (MockedStatic<MetaUtils> mocked = Mockito.mockStatic(MetaUtils.class)) {
            // Stub loadResourceAsString to return our fake contents.
            mocked.when(() -> MetaUtils.loadResourceAsString(resourceName)).thenReturn(fileContents);
            // Let loadMapDefinition execute its real code while still using the stub above.
            mocked.when(() -> MetaUtils.loadMapDefinition(resourceName)).thenCallRealMethod();

            // Act – invoke the method under test.
            Map<String, String> map = MetaUtils.loadMapDefinition(resourceName);

            // Assert – verify the map contains the expected entries and order.
            assertEquals("Map should contain four entries", 4, map.size());
            assertEquals("value1", map.get("key1"));
            assertEquals("value2", map.get("key2"));
            assertEquals("value3", map.get("key3"));
            assertEquals("value with spaces", map.get("key4"));

            // Verify insertion order (LinkedHashMap semantics) using Hamcrest matcher.
            assertThat(map.keySet(), contains("key1", "key2", "key3", "key4"));
        }
    }
}
