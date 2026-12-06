package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_16_STest {

    // Simple class used for aliasing
    private static class TestClass {
    }

    @Test
    public void testAliasTypeName() throws Exception {
        // Build options with an alias for TestClass
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.aliasTypeName(TestClass.class, "TC");
        WriteOptions options = builder.build();

        // Retrieve the internal alias map via reflection (field name may vary across versions)
        Map<String, String> aliasMap = null;
        String[] possibleNames = {"typeAliases", "aliases", "typeAliasMap", "aliasMap"};
        for (String fieldName : possibleNames) {
            try {
                java.lang.reflect.Field f = options.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                Object value = f.get(options);
                if (value instanceof Map) {
                    //noinspection unchecked
                    aliasMap = (Map<String, String>) value;
                    break;
                }
            } catch (NoSuchFieldException ignored) {
                // try next possible name
            }
        }

        assertNotNull("Alias map field could not be located in WriteOptions", aliasMap);
        assertEquals("TC", aliasMap.get(TestClass.class.getName()));
    }
}
