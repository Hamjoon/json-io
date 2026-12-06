package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Map;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_addPermanentAlias_4_SBTest {

    // Simple dummy class used for aliasing
    private static class DummyClass {}

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Obtain the private static map that stores the permanent aliases
        Field mapField = ReadOptionsBuilder.class.getDeclaredField("BASE_ALIAS_MAPPINGS");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) mapField.get(null);

        String className = DummyClass.class.getName();
        String firstAlias = "firstAlias";
        String secondAlias = "secondAlias";

        // Ensure a clean state before the test
        aliasMap.remove(className);

        // Verify the map does not contain the entry initially
        assertFalse("Map should not contain the class before adding alias", aliasMap.containsKey(className));

        // Add first alias and verify
        ReadOptionsBuilder.addPermanentAlias(DummyClass.class, firstAlias);
        assertTrue("Map should contain the class after adding alias", aliasMap.containsKey(className));
        assertEquals("Alias should match the first value added", firstAlias, aliasMap.get(className));

        // Add a second alias for the same class and verify it overwrites the previous one
        ReadOptionsBuilder.addPermanentAlias(DummyClass.class, secondAlias);
        assertEquals("Alias should be updated to the second value", secondAlias, aliasMap.get(className));

        // Clean up to avoid side‑effects on other tests
        aliasMap.remove(className);
    }
}
