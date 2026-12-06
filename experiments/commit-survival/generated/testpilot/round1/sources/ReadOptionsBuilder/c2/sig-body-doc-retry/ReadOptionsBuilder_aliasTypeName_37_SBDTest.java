package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SBDTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add an alias and capture the returned builder for chaining verification
        ReadOptionsBuilder returned = builder.aliasTypeName("com.example.Foo", "FooAlias");

        // Assert: the method returns the same builder instance (fluent API)
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // -----------------------------------------------------------------
        // Use reflection to locate the internal alias map.
        // The exact field name may vary between library versions, so we
        // search for any Map<String,String> field that contains the expected key.
        // -----------------------------------------------------------------
        Map<String, String> aliasMap = null;

        for (Field field : ReadOptionsBuilder.class.getDeclaredFields()) {
            // Look for fields that are assignable from Map
            if (Map.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                Object value = field.get(builder);
                if (value instanceof Map) {
                    @SuppressWarnings("unchecked")
                    Map<String, String> map = (Map<String, String>) value;
                    // Heuristic: the map should contain the key we just added
                    if (map.containsKey("com.example.Foo")) {
                        aliasMap = map;
                        break;
                    }
                }
            }
        }

        // Verify that we actually found the map
        assertNotNull("Could not locate the internal alias map inside ReadOptionsBuilder", aliasMap);

        // Verify that the alias was correctly stored
        assertEquals("Alias map should contain the correct mapping",
                "FooAlias", aliasMap.get("com.example.Foo"));
    }
}
