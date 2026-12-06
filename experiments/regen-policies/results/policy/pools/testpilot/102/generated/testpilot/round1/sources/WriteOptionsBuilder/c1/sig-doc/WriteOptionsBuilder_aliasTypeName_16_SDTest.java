package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_aliasTypeName_16_SDTest {

    // Simple class used for aliasing
    private static class DummyClass {}

    @Test
    public void testAliasTypeName() throws Exception {
        // Build options with an alias for DummyClass
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .aliasTypeName(DummyClass.class, "D");

        // Obtain the built WriteOptions instance
        WriteOptions options = builder.build();

        // The WriteOptions class does not expose the alias map publicly,
        // so we reach in via reflection to verify the internal state.
        Field aliasField = WriteOptions.class.getDeclaredField("typeAliases");
        aliasField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap = (Map<String, String>) aliasField.get(options);

        // Verify that the map contains the expected entry
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias for DummyClass should be stored",
                "D", aliasMap.get(DummyClass.class.getName()));

        // Verify that adding a second alias for the same class overwrites the first one
        builder.aliasTypeName(DummyClass.class, "Dummy");
        WriteOptions options2 = builder.build();
        @SuppressWarnings("unchecked")
        Map<String, String> aliasMap2 = (Map<String, String>) aliasField.get(options2);
        assertEquals("Alias should be overwritten with the latest value",
                "Dummy", aliasMap2.get(DummyClass.class.getName()));
    }
}
