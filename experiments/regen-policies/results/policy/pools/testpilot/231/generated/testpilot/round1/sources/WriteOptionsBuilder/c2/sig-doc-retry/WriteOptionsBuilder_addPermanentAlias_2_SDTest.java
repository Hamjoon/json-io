package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_SDTest {

    /** Simple class used only for this test */
    private static class Dummy {}

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Arrange – the alias we will register
        final String alias = "DummyAlias";

        // Act – add a permanent alias
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, alias);

        // Use reflection to obtain the private static map that stores permanent aliases.
        // The exact field name may differ between json‑io versions, therefore we locate it
        // dynamically by searching for a static Map<Class<?>,String> field.
        Field aliasField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())
                && Map.class.isAssignableFrom(f.getType())) {
                // we have found a static Map field – assume it is the permanent‑alias map
                aliasField = f;
                break;
            }
        }
        assertNotNull("Could not locate the permanent alias map field in WriteOptionsBuilder", aliasField);
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, String> permanentMap = (Map<Class<?>, String>) aliasField.get(null);

        try {
            // Assert – the map contains the expected entry
            assertNotNull("Permanent alias map should not be null", permanentMap);
            assertTrue("Map should contain the Dummy class as a key", permanentMap.containsKey(Dummy.class));
            assertEquals("Alias stored for Dummy class is incorrect", alias, permanentMap.get(Dummy.class));
        } finally {
            // Clean‑up – remove the test entry so it does not affect other tests
            permanentMap.remove(Dummy.class);
        }
    }
}
