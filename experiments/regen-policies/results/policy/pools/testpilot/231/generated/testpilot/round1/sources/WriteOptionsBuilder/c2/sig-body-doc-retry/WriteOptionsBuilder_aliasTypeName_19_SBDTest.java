package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link WriteOptionsBuilder#aliasTypeName(String, String)}.
 */
public class WriteOptionsBuilder_aliasTypeName_19_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange – use a real class that is guaranteed to be on the class‑path.
        String realClassName = java.util.ArrayList.class.getName(); // "java.util.ArrayList"
        String alias = "AList";

        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act
        WriteOptionsBuilder returned = builder.aliasTypeName(realClassName, alias);

        // Assert that the method returns the same builder (fluent API)
        assertSame("aliasTypeName should return the same builder instance for chaining", builder, returned);

        // Locate the internal alias map.  In the current implementation the field is named
        // "typeAliases", but we also keep a fallback that picks the first Map field if the name
        // changes in a future version.
        Field aliasMapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                if ("typeAliases".equals(f.getName())) {
                    aliasMapField = f;
                    break;
                }
                // keep the first Map as a fallback
                if (aliasMapField == null) {
                    aliasMapField = f;
                }
            }
        }
        assertNotNull("Could not locate the internal alias map field in WriteOptionsBuilder", aliasMapField);
        aliasMapField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(builder);

        // Verify that the alias was correctly added.
        assertTrue("Alias map should contain the provided type name", aliasMap.containsKey(realClassName));
        assertEquals("Alias map should map the type name to the provided alias", alias, aliasMap.get(realClassName));
    }
}
