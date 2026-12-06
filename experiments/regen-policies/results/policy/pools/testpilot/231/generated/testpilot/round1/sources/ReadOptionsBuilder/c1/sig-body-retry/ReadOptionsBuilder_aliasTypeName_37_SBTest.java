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

        // Access the private map that stores type‑to‑alias mappings (field name may differ between versions)
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) getAliasMap(builder);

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
     * Utility to read the private alias map via reflection.
     * The actual field name has changed across library versions, so we try the known possibilities.
     *
     * @param builder the ReadOptionsBuilder instance
     * @return the alias map stored inside the builder
     * @throws Exception if reflection fails
     */
    private static Object getAliasMap(ReadOptionsBuilder builder) throws Exception {
        // Known field names in different versions of json‑io
        String[] possibleNames = {"typeAliases", "typeAliasesMap", "typeAliasMap", "typeAliasMapInternal"};
        for (String name : possibleNames) {
            try {
                Field f = builder.getClass().getDeclaredField(name);
                f.setAccessible(true);
                return f.get(builder);
            } catch (NoSuchFieldException ignored) {
                // try next possible name
            }
        }
        // If none of the expected names exist, re‑throw a clear exception
        throw new NoSuchFieldException("Unable to locate the alias map field in ReadOptionsBuilder. Tried: " +
                String.join(", ", possibleNames));
    }
}
