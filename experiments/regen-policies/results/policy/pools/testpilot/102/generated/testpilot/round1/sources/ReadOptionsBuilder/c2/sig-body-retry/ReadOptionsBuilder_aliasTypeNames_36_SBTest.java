package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsString;

public class ReadOptionsBuilder_aliasTypeNames_36_SBTest {

    @Test
    public void testAliasTypeNames() {
        // -----------------------------------------------------------------
        // 1) Normal usage – the supplied map entries must be stored inside the builder
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        Map<String, String> aliases = new HashMap<>();
        aliases.put("A", "com.example.A");
        aliases.put("B", "com.example.B");

        builder.aliasTypeNames(aliases);

        // The alias map is stored in the immutable ReadOptions object produced by the builder.
        ReadOptions options = builder.build();

        // Prefer the public accessor if it exists; otherwise fall back to reflection.
        Map<String, String> internalMap;
        try {
            internalMap = options.getAliasTypeNames();               // public getter (available in recent versions)
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Defensive fallback – use reflection to obtain the private field.
            try {
                java.lang.reflect.Field field = ReadOptions.class.getDeclaredField("aliasTypeNames");
                field.setAccessible(true);
                //noinspection unchecked
                internalMap = (Map<String, String>) field.get(options);
            } catch (Exception reflectionEx) {
                throw new AssertionError("Unable to obtain alias map from ReadOptions", reflectionEx);
            }
        }

        assertNotNull("Internal alias map should not be null", internalMap);
        assertEquals("Internal map should contain exactly the supplied entries", 2, internalMap.size());
        assertEquals("com.example.A", internalMap.get("A"));
        assertEquals("com.example.B", internalMap.get("B"));

        // -----------------------------------------------------------------
        // 2) Duplicate alias – aliasTypeNames should reject duplicates and throw IllegalArgumentException
        // -----------------------------------------------------------------
        Map<String, String> duplicate = new HashMap<>();
        duplicate.put("A", "com.example.Different"); // same alias key as before, different target

        try {
            builder.aliasTypeNames(duplicate);
            fail("Expected IllegalArgumentException due to duplicate alias key");
        } catch (IllegalArgumentException expected) {
            // expected path – verify the message mentions the duplicate key
            assertThat(expected.getMessage(), containsString("A"));
        }

        // Ensure the original map has not been altered by the failed call
        ReadOptions optionsAfterFailure = builder.build();
        Map<String, String> mapAfterFailure;
        try {
            mapAfterFailure = optionsAfterFailure.getAliasTypeNames();
        } catch (Exception e) {
            try {
                java.lang.reflect.Field field = ReadOptions.class.getDeclaredField("aliasTypeNames");
                field.setAccessible(true);
                //noinspection unchecked
                mapAfterFailure = (Map<String, String>) field.get(optionsAfterFailure);
            } catch (Exception reflectionEx) {
                throw new AssertionError("Unable to obtain alias map after failure", reflectionEx);
            }
        }

        assertEquals("Original internal map should remain unchanged after duplicate attempt", 2, mapAfterFailure.size());
        assertEquals("com.example.A", mapAfterFailure.get("A"));
    }
}
