package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_19_SBTest {

    @Test
    public void testAliasTypeName() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Use a real, loadable class for the alias test.
        // java.util.ArrayList is guaranteed to be present on any JDK.
        String realClassName = java.util.ArrayList.class.getName(); // "java.util.ArrayList"
        String alias = "A";

        // Act: add an alias for a fully‑qualified type name
        builder.aliasTypeName(realClassName, alias);

        // Use reflection to obtain the internal alias map (the field name in the library is "typeAliases")
        Field aliasField = WriteOptionsBuilder.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(builder);

        // Assert: the map contains exactly the entry we added
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias map should contain exactly one entry", 1, aliasMap.size());
        assertEquals("Alias for " + realClassName + " should be '" + alias + "'",
                     alias, aliasMap.get(realClassName));

        // Adding the same alias again should not change the map (idempotent)
        builder.aliasTypeName(realClassName, alias);
        assertEquals("Alias map size should remain 1 after re‑adding same alias", 1, aliasMap.size());
        assertEquals("Alias should still be '" + alias + "'",
                     alias, aliasMap.get(realClassName));
    }
}
