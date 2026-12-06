package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_15_SBDTest {

    /** Simple class used only for testing alias handling – it has no built‑in alias. */
    private static class Dummy {}

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a source map with a single alias for a type that has no default alias
        Map<String, String> source = new HashMap<>();
        source.put(Dummy.class.getName(), "DummyAlias");

        // Create a new builder and apply the alias map
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeNames(source);

        // Use reflection to obtain the internal map that stores the aliases
        Field aliasesField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) aliasesField.get(builder);

        // Verify that the internal map contains the expected entry
        assertNotNull("Internal alias map should not be null", internalMap);
        assertEquals("Internal map should contain exactly one entry", 1, internalMap.size());
        assertEquals("Alias for Dummy should be stored",
                "DummyAlias", internalMap.get(Dummy.class.getName()));

        // Modify the original source map after the builder has been configured
        source.put("java.util.List", "ListAlias");

        // The builder's internal map must remain unchanged (i.e., it must be a copy)
        assertEquals("Internal map size must remain unchanged after source map mutation", 1, internalMap.size());
        assertNull("Internal map must not contain the newly added alias from source map",
                internalMap.get("java.util.List"));
    }
}
