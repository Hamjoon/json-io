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
        // Arrange – create a builder and a map of aliases.
        // Use alias names that are *not* already reserved by the library (e.g. "Date" is a built‑in alias for java.util.Date).
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<String, String> original = new HashMap<>();
        original.put("java.util.Date", "MyDateAlias");
        original.put("java.lang.Integer", "MyIntAlias");

        // Act – invoke the method under test and capture the returned builder.
        WriteOptionsBuilder returned = builder.aliasTypeNames(original);

        // Assert – the method returns the same builder (fluent API).
        assertSame("aliasTypeNames should return the same builder for chaining", builder, returned);

        // Use reflection to obtain the private alias map stored inside the builder.
        Field aliasField = WriteOptionsBuilder.class.getDeclaredField("aliasTypeNames");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) aliasField.get(builder);

        // The internal map must contain the same entries as the original map.
        assertEquals("Internal alias map should contain the same entries as the supplied map",
                original, internalMap);

        // The internal map must be a copy, not the same instance.
        assertNotSame("Internal alias map should be a copy, not the original map",
                original, internalMap);

        // Mutate the original map after the call and verify the builder's map is unchanged.
        original.put("java.lang.String", "MyStringAlias");
        assertFalse("Builder's internal map must not reflect changes made to the original map after the call",
                internalMap.containsKey("java.lang.String"));
        assertEquals("Builder's internal map size should remain unchanged after original map mutation",
                2, internalMap.size());
    }
}
