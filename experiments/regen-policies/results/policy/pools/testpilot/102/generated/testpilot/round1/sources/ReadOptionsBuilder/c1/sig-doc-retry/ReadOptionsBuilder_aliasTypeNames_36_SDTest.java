package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_36_SDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map with a single alias entry
        Map<String, String> original = new HashMap<>();
        original.put("java.util.ArrayList", "Array");

        // Create the builder and invoke aliasTypeNames(...)
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptionsBuilder returned = builder.aliasTypeNames(original);

        // The method must return the same builder instance for chaining
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal map that the builder stores.
        // In the current json‑io implementation the field is named "typeAliases".
        Field field = ReadOptionsBuilder.class.getDeclaredField("typeAliases");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) field.get(builder);

        // The internal map must be a copy, not the original reference
        assertNotSame("The internal map must be a copy of the supplied map", original, internalMap);

        // The internal map must contain the same entry that was supplied
        assertEquals("Internal map should contain the same entries as the supplied map",
                original, internalMap);

        // Mutate the original map after the builder has been configured
        original.put("java.util.HashMap", "Map");

        // The internal map must remain unchanged (size still 1)
        assertEquals("Internal map must not be affected by later changes to the original map",
                1, internalMap.size());
        assertFalse("Internal map must not contain the newly added entry",
                internalMap.containsKey("java.util.HashMap"));
    }
}
