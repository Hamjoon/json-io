package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeNames_14_SDTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Arrange – create a builder and a map of aliases
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<String, String> original = new HashMap<>();
        original.put("java.lang.String", "StrAlias");
        original.put("java.util.List", "LstAlias");

        // Act – set the alias map on the builder
        builder.aliasTypeNames(original);

        // Use reflection to obtain the internal map that the builder stores.
        // In json‑io the field is named "typeAliases".
        Field field = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internal = (Map<String, String>) field.get(builder);

        // Assert – the internal map contains the same entries as the original at the time of the call
        assertEquals("StrAlias", internal.get("java.lang.String"));
        assertEquals("LstAlias", internal.get("java.util.List"));

        // Modify the original map after the call and verify the builder's map is unchanged
        original.put("java.lang.Integer", "IntAlias");
        assertNull("Builder should have made a defensive copy of the map", internal.get("java.lang.Integer"));

        // Verify that the internal map is not the same instance as the original map
        assertNotSame("Builder must store a copy, not the original map reference", original, internal);
    }
}
