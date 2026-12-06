package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.Map;

public class MetaUtils_loadMapDefinition_5_SBDTest {

    @Test
    public void testLoadMapDefinition() {
        // Simulated contents of a properties‑style resource file
        String resourceContent = "# comment line\n" +
                "\n" +
                "key1 = value1\n" +
                "key2= value2\n" +
                "   key3= value with spaces   \n" +
                "# another comment\n" +
                "key4= value4";

        // Mock the static call that reads the resource so we can inject the above string
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            mocked.when(() -> ClassUtilities.loadResourceAsString(Mockito.anyString()))
                  .thenReturn(resourceContent);

            // Invoke the method under test
            Map<String, String> map = MetaUtils.loadMapDefinition("dummy.properties");

            // Verify that the map was populated correctly, ignoring comments and blank lines
            assertEquals(4, map.size());
            assertEquals("value1", map.get("key1"));
            assertEquals("value2", map.get("key2"));
            assertEquals("value with spaces", map.get("key3"));
            assertEquals("value4", map.get("key4"));
        }
    }
}
