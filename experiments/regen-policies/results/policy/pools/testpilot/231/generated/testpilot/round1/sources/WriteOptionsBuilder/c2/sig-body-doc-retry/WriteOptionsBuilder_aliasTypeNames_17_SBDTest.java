package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_17_SBDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map with a couple of type‑alias entries.
        // Use alias names that are NOT the default ones used by the library
        // (e.g. java.util.Date is already aliased to "Date", java.lang.Integer to "Integer").
        Map<String, String> source = new HashMap<>();
        source.put("java.util.Date", "MyDateAlias");
        source.put("java.lang.Integer", "MyIntAlias");

        // Create the builder and invoke the method under test
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.aliasTypeNames(source);

        // The method should be fluent – it must return the same builder instance
        assertSame("aliasTypeNames should return the same builder for chaining", builder, returned);

        // Locate the internal map that stores the aliases.
        // WriteOptionsBuilder does not expose it, so we use reflection.
        Field aliasField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                aliasField = f;
                break;
            }
        }
        assertNotNull("WriteOptionsBuilder should contain a Map field for aliases", aliasField);
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) aliasField.get(builder);
        assertNotNull("Internal alias map must not be null after aliasTypeNames()", internalMap);

        // Verify that the internal map contains exactly the entries we supplied
        assertEquals("Internal alias map should contain the same number of entries as the source map",
                source.size(), internalMap.size());
        assertEquals("Date alias should be stored correctly", "MyDateAlias", internalMap.get("java.util.Date"));
        assertEquals("Integer alias should be stored correctly", "MyIntAlias", internalMap.get("java.lang.Integer"));

        // Mutate the original source map after the call – the builder must have made a copy
        source.put("java.lang.String", "MyStringAlias");
        source.remove("java.util.Date");

        // The internal map must remain unchanged
        assertEquals("Internal map must remain unchanged after source map mutation",
                2, internalMap.size());
        assertEquals("Date alias must still be present", "MyDateAlias", internalMap.get("java.util.Date"));
        assertNull("String alias must not appear in internal map", internalMap.get("java.lang.String"));
    }
}
