package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeNames_36_SBDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a source map with a single alias entry
        Map<String, String> source = new HashMap<>();
        source.put("java.util.ArrayList", "ArrayListAlias");

        // Build the options and apply the alias map
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.aliasTypeNames(source);

        // Use reflection to obtain the private alias map inside the builder.
        // In the current implementation the field is named "typeAliases".
        Field aliasField = ReadOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) aliasField.get(builder);

        // Verify that the internal map contains the entry that was supplied
        assertEquals("Internal alias map should contain the entry from the source map",
                "ArrayListAlias", internalMap.get("java.util.ArrayList"));
        assertEquals("Internal alias map should have exactly one entry", 1, internalMap.size());

        // Modify the original source map after the builder has been configured
        source.put("java.util.HashMap", "HashMapAlias");

        // The builder must not see the new entry – it should have made a defensive copy
        assertNull("Builder must not reflect changes made to the original map after configuration",
                internalMap.get("java.util.HashMap"));
        assertEquals("Internal alias map size must remain unchanged after source map mutation",
                1, internalMap.size());
    }
}
