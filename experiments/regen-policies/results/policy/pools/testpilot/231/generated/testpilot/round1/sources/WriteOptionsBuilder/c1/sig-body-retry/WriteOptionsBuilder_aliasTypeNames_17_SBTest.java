package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_17_SBTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Prepare a map of fully‑qualified type names to aliases.
        // The WriteOptionsBuilder.aliasTypeNames method expects the map in this direction
        // (type name -> alias) and will store the reverse mapping internally.
        Map<String, String> input = new HashMap<>();
        input.put("java.util.Date", "DateAlias");
        input.put("java.lang.String", "StringAlias");

        // Create the builder and invoke the method under test
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptionsBuilder returned = builder.aliasTypeNames(input);

        // The method should be fluent – it must return the same builder instance
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Use reflection to obtain the internal map that stores the aliases.
        // The field name in the current json‑io implementation is "typeAliases".
        // If the implementation changes, we fall back to a field named "aliases".
        Field aliasField;
        try {
            aliasField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        } catch (NoSuchFieldException e) {
            aliasField = WriteOptionsBuilder.class.getDeclaredField("aliases");
        }
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) aliasField.get(builder);

        // Verify that all entries from the input map are present in the internal map,
        // but note that the internal map stores alias -> type name (the reverse).
        assertEquals("Internal alias map should contain exactly the supplied entries",
                input.size(), internalMap.size());

        for (Map.Entry<String, String> entry : input.entrySet()) {
            String typeName = entry.getKey();
            String alias = entry.getValue();

            assertTrue("Alias '" + alias + "' should be present", internalMap.containsKey(alias));
            assertEquals("Alias '" + alias + "' should map to the correct type name",
                    typeName, internalMap.get(alias));
        }
    }
}
