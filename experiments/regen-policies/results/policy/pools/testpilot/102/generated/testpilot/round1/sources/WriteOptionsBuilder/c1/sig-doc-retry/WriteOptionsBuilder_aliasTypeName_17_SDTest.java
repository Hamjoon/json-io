package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_17_SDTest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add an alias and verify that the builder returns itself for chaining
        WriteOptionsBuilder returned = builder.aliasTypeName("java.util.ArrayList", "AL");
        assertSame("aliasTypeName should return the same builder instance for chaining", builder, returned);

        // Add a second alias to ensure multiple entries are handled
        builder.aliasTypeName("java.util.HashMap", "HM");

        // Build the WriteOptions to inspect the internal alias map
        WriteOptions options = builder.build();

        // The WriteOptions class stores type aliases in a private field named "typeAliases".
        // Use reflection to obtain that map for verification.
        Map<String, String> aliasMap = null;
        try {
            Field field = WriteOptions.class.getDeclaredField("typeAliases");
            field.setAccessible(true);
            //noinspection unchecked
            aliasMap = (Map<String, String>) field.get(options);
        } catch (Exception e) {
            fail("Unable to access typeAliases field via reflection: " + e);
        }

        // Assert: the map contains the expected entries
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias for java.util.ArrayList should be 'AL'", "AL", aliasMap.get("java.util.ArrayList"));
        assertEquals("Alias for java.util.HashMap should be 'HM'", "HM", aliasMap.get("java.util.HashMap"));
        assertEquals("Alias map should contain exactly 2 entries", 2, aliasMap.size());
    }
}
