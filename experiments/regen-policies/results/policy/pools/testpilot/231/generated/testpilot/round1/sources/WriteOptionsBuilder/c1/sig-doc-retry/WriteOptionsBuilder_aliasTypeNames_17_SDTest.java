package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_17_SDTest {

    /** Simple placeholder class used only for the alias test – it has no built‑in alias. */
    public static class Dummy {}

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map with a single alias entry for a type that has no default alias
        Map<String, String> original = new HashMap<>();
        original.put(Dummy.class.getName(), "DummyAlias");

        // Create a builder and invoke aliasTypeNames
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.aliasTypeNames(original);

        // Verify fluent API – the same builder instance is returned
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Modify the original map after the call – the builder must not see this change
        original.put("java.util.List", "ListAlias");

        // Use reflection to obtain the private field that stores the aliases
        Field aliasField = WriteOptionsBuilder.class.getDeclaredField("aliasTypeNames");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) aliasField.get(builder);

        // The internal map must be a copy, not the original reference
        assertNotSame("Builder should store a copy of the map, not the original reference", original, internalMap);

        // It must contain only the entry that existed at the time of the call
        assertEquals("Internal map should contain exactly one entry", 1, internalMap.size());
        assertEquals("DummyAlias", internalMap.get(Dummy.class.getName()));
        assertFalse("Internal map must not contain entries added later to the original map",
                internalMap.containsKey("java.util.List"));
    }
}
