package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.LinkedHashMap;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#aliasTypeNames(java.util.Map)}.
 */
public class WriteOptionsBuilder_aliasTypeNames_15_SBTest {

    @Test
    public void testAliasTypeNames() throws Exception {
        // Arrange: create a builder and a map of type‑name → alias entries.
        // Use real classes that are guaranteed to exist on the classpath.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Map<String, String> aliases = new LinkedHashMap<>();
        aliases.put("java.util.ArrayList", "ArrayListAlias");
        aliases.put("java.util.HashMap", "HashMapAlias");

        // Act: invoke the method under test.
        WriteOptionsBuilder returned = builder.aliasTypeNames(aliases);

        // Assert: the method returns the same builder (fluent API).
        assertSame("aliasTypeNames should return the same builder instance", builder, returned);

        // Use reflection to obtain the private field that stores the aliases.
        // The field name in json‑io's WriteOptionsBuilder is "typeAliases".
        Field field = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> internalMap = (Map<String, String>) field.get(builder);

        // Verify that all supplied aliases are present in the internal map.
        assertEquals("Internal alias map should contain exactly the supplied entries",
                aliases.size(), internalMap.size());
        for (Map.Entry<String, String> e : aliases.entrySet()) {
            assertTrue("Alias for " + e.getKey() + " should be present",
                    internalMap.containsKey(e.getKey()));
            assertEquals("Alias value should match", e.getValue(), internalMap.get(e.getKey()));
        }
    }
}
