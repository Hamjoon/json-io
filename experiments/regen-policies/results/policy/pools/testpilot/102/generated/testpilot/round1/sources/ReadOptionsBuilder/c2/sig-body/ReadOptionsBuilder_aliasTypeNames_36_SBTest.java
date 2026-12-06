package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_36_SBTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // -----------------------------------------------------------------
        // 1) Normal usage – the supplied map entries must be stored inside the builder
        // -----------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        Map<String, String> aliases = new HashMap<>();
        aliases.put("A", "com.example.A");
        aliases.put("B", "com.example.B");

        builder.aliasTypeNames(aliases);

        // The internal map is private; obtain it via reflection
        Field field = ReadOptionsBuilder.class.getDeclaredField("aliasTypeNames");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) field.get(builder);

        assertNotNull("Internal alias map should not be null", internalMap);
        assertEquals("Internal map should contain exactly the supplied entries", 2, internalMap.size());
        assertEquals("com.example.A", internalMap.get("A"));
        assertEquals("com.example.B", internalMap.get("B"));

        // -----------------------------------------------------------------
        // 2) Duplicate alias – addUniqueAlias should reject duplicates and throw IllegalArgumentException
        // -----------------------------------------------------------------
        Map<String, String> duplicate = new HashMap<>();
        duplicate.put("A", "com.example.Different"); // same alias key as before, different target

        try {
            builder.aliasTypeNames(duplicate);
            fail("Expected IllegalArgumentException due to duplicate alias key");
        } catch (IllegalArgumentException expected) {
            // expected path – verify the message mentions the duplicate key
            assertThat(expected.getMessage(), org.hamcrest.Matchers.containsString("A"));
        }

        // Ensure the original map has not been altered by the failed call
        assertEquals("Original internal map should remain unchanged after duplicate attempt", 2, internalMap.size());
        assertEquals("com.example.A", internalMap.get("A"));
    }
}
