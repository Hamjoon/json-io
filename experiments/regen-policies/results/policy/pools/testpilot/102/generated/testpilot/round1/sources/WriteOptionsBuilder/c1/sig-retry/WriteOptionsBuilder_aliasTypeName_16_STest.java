package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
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

        // The alias map is stored inside the builder (not the WriteOptions instance).
        // Retrieve it via reflection – the field name has changed across library versions,
        // so we try a few plausible names.
        Map<String, String> aliasMap = null;
        String[] possibleNames = {"typeAliases", "aliases", "typeAliasMap", "aliasMap"};
        for (String fieldName : possibleNames) {
            try {
                Field f = builder.getClass().getDeclaredField(fieldName);
                f.setAccessible(true);
                Object value = f.get(builder);
                if (value instanceof Map) {
                    //noinspection unchecked
                    aliasMap = (Map<String, String>) value;
                    break;
                }
            } catch (NoSuchFieldException ignored) {
                // try next possible name
            }
        }

        assertNotNull("Alias map field could not be located in WriteOptionsBuilder", aliasMap);
        assertEquals("TC", aliasMap.get(TestClass.class.getName()));
    }
}
