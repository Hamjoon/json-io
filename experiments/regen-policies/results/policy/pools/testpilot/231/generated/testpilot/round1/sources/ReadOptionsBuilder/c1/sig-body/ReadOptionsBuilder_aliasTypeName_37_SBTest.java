package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SBTest {

    /** Simple classes used for alias testing */
    public static class DummyClass {}
    public static class AnotherDummy {}

    @Test
    public void testAliasTypeName() throws Exception {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify fluent return
        ReadOptionsBuilder returned = builder.aliasTypeName(DummyClass.class, "myAlias");
        assertSame("aliasTypeName should return the same builder instance for chaining", builder, returned);

        // Access the private map that stores type‑to‑alias mappings
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) getPrivateField(builder, "typeAliases");

        // The map must contain the expected entry
        assertEquals("Alias map should contain the supplied alias for DummyClass",
                "myAlias", aliasMap.get(DummyClass.class.getName()));

        // Adding a second, distinct alias should succeed
        builder.aliasTypeName(AnotherDummy.class, "anotherAlias");
        assertEquals("Alias map should contain the second alias as well",
                "anotherAlias", aliasMap.get(AnotherDummy.class.getName()));

        // Adding a duplicate alias for a different class must fail (addUniqueAlias checks for duplicates)
        try {
            builder.aliasTypeName(DummyClass.class, "anotherAlias");
            fail("Expected IllegalArgumentException when adding a duplicate alias");
        } catch (IllegalArgumentException expected) {
            // expected exception – test passes
        }
    }

    /**
     * Utility to read a private field via reflection.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the private field
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
