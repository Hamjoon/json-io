package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_14_SBDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // arrange – original map with two entries that are NOT already aliased by the library
        Map<String, String> original = new HashMap<>();
        original.put("java.util.ArrayList", "ArrayListAlias");
        original.put("java.util.HashMap", "HashMapAlias");

        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // act – invoke the method under test and capture the returned builder
        WriteOptionsBuilder returned = builder.aliasTypeNames(original);

        // assert – the method returns the same builder (fluent API)
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // locate the internal map that stores the aliases.
        // The field is called "typeAliases" in the current implementation,
        // but we fall back to the first Map‑typed field if the name changes.
        Field aliasField = null;
        try {
            aliasField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        } catch (NoSuchFieldException ignored) {
            // fall back – find the first Map field
            for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    aliasField = f;
                    break;
                }
            }
        }
        assertNotNull("Could not locate internal alias map field via reflection", aliasField);
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) aliasField.get(builder);

        // the internal map must contain exactly the entries we supplied
        assertEquals("Internal alias map should have the same size as the supplied map",
                original.size(), internalMap.size());
        assertTrue("Internal alias map should contain the supplied entries",
                internalMap.entrySet().containsAll(original.entrySet()));

        // modify the original map after the call – the builder must not be affected
        original.put("java.lang.String", "StringAlias");
        assertFalse("Internal alias map must be independent of the original map after modification",
                internalMap.containsKey("java.lang.String"));
    }
}
