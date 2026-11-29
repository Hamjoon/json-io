package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SDTest {

    // Simple class used for aliasing
    private static class SampleClass {
        public int value = 42;
    }

    /**
     * Helper that uses reflection to obtain the internal alias map from a {@link ReadOptions}
     * instance. The map is package‑private in the library, so we need reflection to access it
     * from the test code.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Class<?>> getAliasMap(ReadOptions options) {
        try {
            Field field = ReadOptions.class.getDeclaredField("aliasMap");
            field.setAccessible(true);
            return (Map<String, Class<?>>) field.get(options);
        } catch (Exception e) {
            throw new RuntimeException("Unable to access aliasMap field on ReadOptions", e);
        }
    }

    @Test
    public void testAliasTypeName() {
        // Arrange – create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act – register an alias and build the options
        ReadOptionsBuilder returnedBuilder = builder.aliasTypeName(SampleClass.class, "SampleAlias");
        ReadOptions options = builder.build();

        // Assert – the builder should be returned for chaining
        assertSame("aliasTypeName should return the same builder instance for chaining",
                builder, returnedBuilder);

        // Assert – the alias map inside the built ReadOptions must contain the mapping
        Map<String, Class<?>> aliasMap = getAliasMap(options);
        assertNotNull("ReadOptions should contain a non‑null alias map", aliasMap);
        assertTrue("Alias map should contain the registered alias",
                aliasMap.containsKey("SampleAlias"));
        assertEquals("Alias should map to the correct class",
                SampleClass.class,
                aliasMap.get("SampleAlias"));
    }
}
