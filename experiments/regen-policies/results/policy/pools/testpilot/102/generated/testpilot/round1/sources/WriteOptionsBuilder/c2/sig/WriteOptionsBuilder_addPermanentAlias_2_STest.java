package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addPermanentAlias_2_STest {

    // Simple test class to use as a key for the alias map
    private static class Dummy {}

    @Test
    public void testAddPermanentAlias() throws Exception {
        // Ensure the map is clean before we start
        Field mapField = WriteOptionsBuilder.class.getDeclaredField("permanentAliases");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, String> aliasMap = (Map<Class<?>, String>) mapField.get(null);
        aliasMap.remove(Dummy.class);

        // Add a permanent alias for Dummy.class
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, "MyDummyAlias");

        // Verify that the alias was stored correctly
        assertTrue("Alias map should contain the Dummy class", aliasMap.containsKey(Dummy.class));
        assertEquals("Alias value should match the one supplied", "MyDummyAlias", aliasMap.get(Dummy.class));

        // Clean up so other tests are not affected
        aliasMap.remove(Dummy.class);
    }
}
