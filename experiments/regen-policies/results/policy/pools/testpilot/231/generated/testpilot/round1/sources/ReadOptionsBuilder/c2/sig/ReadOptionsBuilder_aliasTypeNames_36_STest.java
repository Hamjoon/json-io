package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_36_STest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map of aliases
        Map<String, String> original = new HashMap<>();
        original.put("A", "com.example.A");
        original.put("B", "com.example.B");

        // Build the ReadOptions using the builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Object readOptions = builder.aliasTypeNames(original).build(); // build() returns the ReadOptions instance

        // Use reflection to obtain the internal alias map (covers both public getter or private field)
        Field aliasField;
        try {
            // Prefer a public getter if it exists
            readOptions.getClass().getMethod("getAliasTypeNames");
            // If the method exists, invoke it
            @SuppressWarnings("unchecked")
            Map<String, String> stored = (Map<String, String>) readOptions.getClass()
                    .getMethod("getAliasTypeNames")
                    .invoke(readOptions);
            assertEquals("The stored alias map should be equal to the original map", original, stored);
        } catch (NoSuchMethodException e) {
            // Fall back to direct field access
            aliasField = readOptions.getClass().getDeclaredField("aliasTypeNames");
            aliasField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> stored = (Map<String, String>) aliasField.get(readOptions);
            assertEquals("The stored alias map should be equal to the original map", original, stored);
        }

        // Verify that the builder makes a defensive copy (modifying the original map after build must not affect the stored map)
        original.put("C", "com.example.C");

        // Retrieve the stored map again (using the same reflection logic)
        Map<String, String> storedAfterModification;
        try {
            storedAfterModification = (Map<String, String>) readOptions.getClass()
                    .getMethod("getAliasTypeNames")
                    .invoke(readOptions);
        } catch (NoSuchMethodException ex) {
            aliasField = readOptions.getClass().getDeclaredField("aliasTypeNames");
            aliasField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> tmp = (Map<String, String>) aliasField.get(readOptions);
            storedAfterModification = tmp;
        }

        assertFalse("Stored map must not contain the newly added entry from the original map",
                storedAfterModification.containsKey("C"));
    }
}
