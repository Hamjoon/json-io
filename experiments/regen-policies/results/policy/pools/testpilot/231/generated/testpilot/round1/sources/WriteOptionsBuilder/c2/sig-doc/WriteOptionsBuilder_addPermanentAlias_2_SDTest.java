package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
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
        // The field name in the current json‑io implementation is "permanentAliases".
        Field field = WriteOptionsBuilder.class.getDeclaredField("permanentAliases");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, String> permanentMap = (Map<Class<?>, String>) field.get(null);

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
