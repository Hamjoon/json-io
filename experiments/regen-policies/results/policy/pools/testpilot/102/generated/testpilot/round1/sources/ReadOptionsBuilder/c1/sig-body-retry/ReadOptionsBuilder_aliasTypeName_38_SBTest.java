package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_38_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add an alias using the method under test
        ReadOptionsBuilder returned = builder.aliasTypeName("com.example.Foo", "FooAlias");

        // Assert: the method returns the same builder (fluent API)
        assertSame("aliasTypeName should return the same builder instance", builder, returned);

        // Use reflection to access the private alias map inside the builder (search super‑classes as well)
        Field aliasField = findFieldRecursively(ReadOptionsBuilder.class, "typeAliases");
        assertNotNull("The field 'typeAliases' should exist in ReadOptionsBuilder hierarchy", aliasField);
        aliasField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(builder);

        // Verify that the alias map contains the expected entry
        assertNotNull("Alias map should not be null after adding an alias", aliasMap);
        assertTrue("Alias map should contain the type name as a key", aliasMap.containsKey("com.example.Foo"));
        assertEquals("Alias map should map the type name to the provided alias",
                "FooAlias", aliasMap.get("com.example.Foo"));
    }

    /**
     * Walks up the class hierarchy to locate a declared field with the given name.
     *
     * @param start the class to start the search from
     * @param name  the field name to look for
     * @return the {@link Field} if found, otherwise {@code null}
     */
    private static Field findFieldRecursively(Class<?> start, String name) {
        Class<?> current = start;
        while (current != null) {
            try {
                return current.getDeclaredField(name);
            } catch (NoSuchFieldException ignored) {
                // Continue searching in the superclass
                current = current.getSuperclass();
            }
        }
        return null;
    }
}
