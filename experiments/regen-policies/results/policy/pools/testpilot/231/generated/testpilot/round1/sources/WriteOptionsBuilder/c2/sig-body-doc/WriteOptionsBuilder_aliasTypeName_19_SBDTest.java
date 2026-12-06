package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link WriteOptionsBuilder#aliasTypeName(String, String)}.
 */
public class WriteOptionsBuilder_aliasTypeName_19_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act
        WriteOptionsBuilder returned = builder.aliasTypeName("com.example.Foo", "F");

        // Assert that the method returns the same builder (fluent API)
        assertSame("aliasTypeName should return the same builder instance for chaining", builder, returned);

        // Use reflection to locate the internal alias map.
        // The implementation stores aliases in a Map<String,String> field (named "typeAliases" in current versions).
        Field aliasMapField = null;
        for (Field f : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: the first Map field is likely the alias map.
                aliasMapField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal alias map field in WriteOptionsBuilder", aliasMapField);
        aliasMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasMapField.get(builder);

        // Verify that the alias was correctly added.
        assertTrue("Alias map should contain the provided type name", aliasMap.containsKey("com.example.Foo"));
        assertEquals("Alias map should map the type name to the provided alias", "F", aliasMap.get("com.example.Foo"));
    }
}
