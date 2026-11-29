package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_16_STest {

    // Simple dummy class used for aliasing
    public static class Dummy {}

    @Test
    public void testAliasTypeName() throws Exception {
        // Build WriteOptions with an alias for Dummy.class
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder()
                .aliasTypeName(Dummy.class, "DUMMY_ALIAS");
        WriteOptions options = builder.build();

        // The alias map is stored inside WriteOptions (field name may be "typeAliases")
        // Use reflection to obtain it without relying on public API.
        Field aliasField = null;
        Class<?> cls = options.getClass();
        // Look for a field that holds the alias map – common names are "typeAliases" or "aliases"
        while (cls != null && aliasField == null) {
            try {
                aliasField = cls.getDeclaredField("typeAliases");
            } catch (NoSuchFieldException e) {
                try {
                    aliasField = cls.getDeclaredField("aliases");
                } catch (NoSuchFieldException ignored) {
                    // continue searching in superclass
                }
            }
            cls = cls.getSuperclass();
        }
        assertNotNull("Alias map field not found in WriteOptions", aliasField);
        aliasField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(options);
        assertNotNull("Alias map should not be null", aliasMap);

        // Verify that the alias for Dummy.class is correctly stored
        String storedAlias = aliasMap.get(Dummy.class.getName());
        assertEquals("Alias for Dummy class should match the one supplied",
                "DUMMY_ALIAS", storedAlias);
    }
}
