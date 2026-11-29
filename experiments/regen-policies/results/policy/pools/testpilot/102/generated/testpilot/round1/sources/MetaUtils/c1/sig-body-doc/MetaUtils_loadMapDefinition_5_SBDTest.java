package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Iterator;
import java.util.Map;

import static org.junit.Assert.*;

public class MetaUtils_loadMapDefinition_5_SBDTest {

    @Test
    public void testLoadMapDefinition() {
        // Arrange – fake resource name and its contents
        String resName = "myTest.properties";
        String fileContent = "# This is a comment\n" +
                             "key1 = value1\n" +
                             "   key2= value2   \n" +
                             "\n" +
                             "key3=value3\n";

        // Mock the static call to ClassUtilities.loadResourceAsString(...)
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            mocked.when(() -> ClassUtilities.loadResourceAsString(resName))
                  .thenReturn(fileContent);

            // Act – invoke the method under test
            Map<String, String> map = MetaUtils.loadMapDefinition(resName);

            // Assert – map is correctly populated and order is preserved
            assertNotNull("Returned map should not be null", map);
            assertEquals("Map should contain three entries", 3, map.size());

            // Verify individual key/value pairs
            assertEquals("value1", map.get("key1"));
            assertEquals("value2", map.get("key2"));
            assertEquals("value3", map.get("key3"));

            // Verify insertion order (LinkedHashMap semantics)
            Iterator<Map.Entry<String, String>> it = map.entrySet().iterator();

            assertTrue(it.hasNext());
            Map.Entry<String, String> e1 = it.next();
            assertEquals("key1", e1.getKey());
            assertEquals("value1", e1.getValue());

            assertTrue(it.hasNext());
            Map.Entry<String, String> e2 = it.next();
            assertEquals("key2", e2.getKey());
            assertEquals("value2", e2.getValue());

            assertTrue(it.hasNext());
            Map.Entry<String, String> e3 = it.next();
            assertEquals("key3", e3.getKey());
            assertEquals("value3", e3.getValue());

            assertFalse("No more entries should be present", it.hasNext());
        }
    }
}
