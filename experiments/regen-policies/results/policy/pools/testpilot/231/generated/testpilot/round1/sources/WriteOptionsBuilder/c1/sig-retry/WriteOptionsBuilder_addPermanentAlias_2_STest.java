package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link WriteOptionsBuilder#addPermanentAlias(Class, String)}.
 *
 * The permanent‑alias map is held in {@link JsonWriter}, not directly in {@link WriteOptionsBuilder}.
 * This test locates that map via reflection, clears it, adds aliases through the builder API,
 * and verifies the expected behaviour.
 */
public class WriteOptionsBuilder_addPermanentAlias_2_STest {

    @Test
    public void testAddPermanentAlias() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – locate the internal permanent‑alias map in JsonWriter and clear it.
        // -----------------------------------------------------------------
        Field aliasField = null;
        for (Field f : JsonWriter.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())
                && f.getName().toLowerCase().contains("alias")) {
                aliasField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the permanent‑alias map field in JsonWriter", aliasField);
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, String> aliasMap = (Map<Class<?>, String>) aliasField.get(null);
        aliasMap.clear();

        // -----------------------------------------------------------------
        // Act – add a permanent alias for a dummy class.
        // -----------------------------------------------------------------
        class Dummy {}
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, "MyDummy");

        // -----------------------------------------------------------------
        // Assert – the map contains the expected entry.
        // -----------------------------------------------------------------
        assertEquals("Alias for Dummy should be stored", "MyDummy", aliasMap.get(Dummy.class));
        assertEquals("Map should contain exactly one entry", 1, aliasMap.size());

        // -----------------------------------------------------------------
        // Act – add a second alias for the same class (should replace).
        // -----------------------------------------------------------------
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, "YourDummy");

        // -----------------------------------------------------------------
        // Assert – the alias is updated and the map size is unchanged.
        // -----------------------------------------------------------------
        assertEquals("Alias for Dummy should be updated", "YourDummy", aliasMap.get(Dummy.class));
        assertEquals("Map should still contain exactly one entry after replacement", 1, aliasMap.size());
    }
}
