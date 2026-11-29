package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_35_SBTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a builder and a map of aliases
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Map<String, String> aliases = new HashMap<>();
        aliases.put("myList", "java.util.ArrayList");
        aliases.put("myMap",  "java.util.HashMap");

        // Apply the aliases via the method under test
        builder.aliasTypeNames(aliases);

        // Use reflection to obtain the private alias map inside the builder.
        // In the current implementation the field is named "typeAliases".
        Field aliasField = ReadOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) aliasField.get(builder);

        // Verify that the internal map contains exactly the entries we supplied
        assertEquals("Internal alias map should contain the same number of entries",
                aliases.size(), internalMap.size());
        assertTrue("Internal map should contain key 'myList'", internalMap.containsKey("myList"));
        assertEquals("java.util.ArrayList", internalMap.get("myList"));
        assertTrue("Internal map should contain key 'myMap'", internalMap.containsKey("myMap"));
        assertEquals("java.util.HashMap", internalMap.get("myMap"));

        // Now verify that adding a duplicate alias (same key, different value) results in an exception
        Map<String, String> duplicate = new HashMap<>();
        duplicate.put("myList", "java.util.LinkedList"); // same alias, different target class

        try {
            builder.aliasTypeNames(duplicate);
            fail("Expected IllegalArgumentException when adding a duplicate alias");
        } catch (IllegalArgumentException expected) {
            // Expected – the builder should reject duplicate alias names
        }
    }
}
