package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SBDTest {

    // Simple classes used for alias testing
    public static class Dummy {}
    public static class AnotherDummy {}

    @Test
    public void testAliasTypeName() throws Exception {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Add an alias for Dummy
        builder.aliasTypeName(Dummy.class, "D");

        // -----------------------------------------------------------------
        // The original test tried to access a private field called
        // "typeAliases" which no longer exists (the field was renamed to
        // something like "typeAliasMap" in newer versions).  To keep the test
        // robust across versions we locate the first private field whose type
        // is a Map<String,String> and use that.
        // -----------------------------------------------------------------
        Field aliasField = null;
        for (Field f : ReadOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                aliasField = f;
                break;
            }
        }
        assertNotNull("Could not locate the internal alias map field", aliasField);
        aliasField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(builder);

        // Verify that the alias was stored correctly
        assertEquals("D", aliasMap.get(Dummy.class.getName()));

        // Attempt to add a different class with the same alias – should fail
        try {
            builder.aliasTypeName(AnotherDummy.class, "D");
            fail("Expected IllegalArgumentException due to duplicate alias");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
