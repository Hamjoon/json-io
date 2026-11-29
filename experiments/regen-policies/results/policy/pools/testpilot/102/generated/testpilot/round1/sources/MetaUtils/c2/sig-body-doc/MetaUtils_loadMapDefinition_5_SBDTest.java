package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Map;
import java.util.Iterator;
import java.util.LinkedHashMap;

import static org.junit.Assert.*;

public class MetaUtils_loadMapDefinition_5_SBDTest {

    @Test
    public void testLoadMapDefinition() {
        // Prepare a fake resource content with comments, blank lines and various spacing
        String fakeFile = ""
                + "# This is a comment line\n"
                + "\n"
                + "key1 = value1\n"
                + "key2= value2\n"
                + "   key3=   value3   \n"
                + "# Another comment\n";

        // Mock the static call to ClassUtilities.loadResourceAsString(...)
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            mocked.when(() -> ClassUtilities.loadResourceAsString("test.properties"))
                  .thenReturn(fakeFile);

            // Call the method under test
            Map<String, String> result = MetaUtils.loadMapDefinition("test.properties");

            // Verify the map size
            assertEquals("Map should contain three entries", 3, result.size());

            // Verify each key/value pair is trimmed correctly
            assertEquals("value1", result.get("key1"));
            assertEquals("value2", result.get("key2"));
            assertEquals("value3", result.get("key3"));

            // Verify insertion order is preserved (LinkedHashMap semantics)
            Iterator<String> it = result.keySet().iterator();
            assertEquals("key1", it.next());
            assertEquals("key2", it.next());
            assertEquals("key3", it.next());
        }
    }
}
