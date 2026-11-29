package com.cedarsoftware.io;

import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_19_SDTest {

    @Test
    public void testAliasTypeName() {
        // Arrange: create a fresh builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add an alias and capture the returned builder for chaining verification
        WriteOptionsBuilder returned = builder.aliasTypeName("java.util.Date", "DateAlias");

        // Assert: the method returns the same builder instance (fluent API)
        assertSame("aliasTypeName should return the same builder for chaining", builder, returned);

        // Build the WriteOptions to inspect the internal alias map
        WriteOptions options = builder.build();

        // Retrieve the internal alias map via reflection (avoids reliance on a public getter)
        Map<String, String> aliasMap = null;
        try {
            java.lang.reflect.Field field = WriteOptions.class.getDeclaredField("typeAliases");
            field.setAccessible(true);
            //noinspection unchecked
            aliasMap = (Map<String, String>) field.get(options);
        } catch (Exception e) {
            fail("Failed to access the internal typeAliases map: " + e);
        }

        // Verify the alias map contents
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias map should contain exactly one entry", 1, aliasMap.size());
        assertEquals("Alias value should match the one supplied",
                "DateAlias", aliasMap.get("java.util.Date"));
    }
}
