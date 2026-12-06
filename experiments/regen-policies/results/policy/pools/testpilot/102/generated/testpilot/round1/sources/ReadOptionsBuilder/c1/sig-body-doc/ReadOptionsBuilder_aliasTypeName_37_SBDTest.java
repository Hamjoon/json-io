package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a builder and define two distinct aliases
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add aliases for two different classes
        builder.aliasTypeName(String.class, "StrAlias");
        builder.aliasTypeName(Integer.class, "IntAlias");

        // Use reflection to obtain the internal alias map (type name -> alias mapping)
        Field aliasField = ReadOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(builder);

        // Assert: the map contains exactly the two expected entries
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias map should contain two entries", 2, aliasMap.size());

        // The internal implementation stores alias as the key and the fully‑qualified type name as the value.
        assertEquals("Alias for String should map to its class name",
                String.class.getName(), aliasMap.get("StrAlias"));
        assertEquals("Alias for Integer should map to its class name",
                Integer.class.getName(), aliasMap.get("IntAlias"));
    }
}
