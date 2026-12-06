package com.cedarsoftware.io;

import com.cedarsoftware.io.MetaUtils;
import com.cedarsoftware.util.ClassUtilities;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class MetaUtils_loadMapDefinition_5_SBTest {

    @Test
    public void testLoadMapDefinition() {
        // ---------- Successful parsing ----------
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            String resourceContent = "# This is a comment\n"
                    + "key1 = value1\n"
                    + "\n"
                    + "key2=value2\n"
                    + "   # another comment\n"
                    + "key3=   value3   ";
            mocked.when(() -> ClassUtilities.loadResourceAsString("testMap.def"))
                  .thenReturn(resourceContent);

            Map<String, String> result = MetaUtils.loadMapDefinition("testMap.def");

            assertNotNull("Result map should not be null", result);
            assertEquals("Map should contain three entries", 3, result.size());
            assertEquals("value1", result.get("key1"));
            assertEquals("value2", result.get("key2"));
            assertEquals("value3", result.get("key3"));
        }

        // ---------- Exception handling ----------
        try (MockedStatic<ClassUtilities> mocked = Mockito.mockStatic(ClassUtilities.class)) {
            mocked.when(() -> ClassUtilities.loadResourceAsString("bad.def"))
                  .thenThrow(new RuntimeException("IO error"));

            try {
                MetaUtils.loadMapDefinition("bad.def");
                fail("Expected IllegalArgumentException to be thrown");
            } catch (IllegalArgumentException e) {
                assertThat(e.getMessage(), containsString("Error reading in bad.def"));
            }
        }
    }
}
