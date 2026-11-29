package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Map;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_38_SBDTest {

    @Test
    public void testAliasTypeName() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Verify that the method returns the same builder instance (chaining)
        ReadOptionsBuilder returned = builder.aliasTypeName("java.util.Date", "DateAlias");
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Add a second alias
        builder.aliasTypeName("java.lang.Integer", "IntAlias");

        // Build the ReadOptions object that holds the alias map
        ReadOptions options = builder.build();

        // Retrieve the internal type‑alias map via reflection (ReadOptions does not expose it publicly)
        Map<String, String> typeAliases = null;
        try {
            Field field = ReadOptions.class.getDeclaredField("typeAliases");
            field.setAccessible(true);
            //noinspection unchecked
            typeAliases = (Map<String, String>) field.get(options);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access typeAliases field in ReadOptions: " + e);
        }

        // Basic sanity checks
        assertNotNull("The type‑alias map should not be null", typeAliases);
        assertEquals("There should be exactly two aliases registered", 2, typeAliases.size());

        // Verify that each alias was stored correctly
        assertEquals("DateAlias", typeAliases.get("java.util.Date"));
        assertEquals("IntAlias", typeAliases.get("java.lang.Integer"));
    }
}
