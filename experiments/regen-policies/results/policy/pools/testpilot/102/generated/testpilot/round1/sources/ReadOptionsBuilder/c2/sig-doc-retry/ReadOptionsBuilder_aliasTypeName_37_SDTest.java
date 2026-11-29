package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_aliasTypeName_37_SDTest {

    // Simple class used for aliasing
    public static class SampleClass {
        public int value = 42;
    }

    @Test
    public void testAliasTypeName() {
        // Arrange: create a builder and register an alias for SampleClass
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String alias = "MySample";

        // Act: add the alias
        builder.aliasTypeName(SampleClass.class, alias);

        // Assert: the builder’s alias map contains the expected entry
        Map<String, Class<?>> builderAliasMap = builder.getAliasMap();
        assertNotNull("Alias map should be initialized on the builder", builderAliasMap);
        assertEquals("Alias should map to the correct class on the builder",
                SampleClass.class,
                builderAliasMap.get(alias));

        // Build the ReadOptions and verify that the alias information was transferred
        ReadOptions options = builder.build();
        assertNotNull("ReadOptions should not be null", options);

        // The alias map is not exposed via a public getter, so we obtain it via reflection
        @SuppressWarnings("unchecked")
        Map<String, Class<?>> optionsAliasMap = (Map<String, Class<?>>) ReflectionUtil.getFieldValue(options, "aliasMap");
        assertNotNull("Alias map should be initialized in ReadOptions", optionsAliasMap);
        assertEquals("Alias should map to the correct class in ReadOptions",
                SampleClass.class,
                optionsAliasMap.get(alias));
    }

    /** Simple reflection helper used only by the test. */
    private static class ReflectionUtil {
        static Object getFieldValue(Object target, String fieldName) {
            try {
                java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
                field.setAccessible(true);
                return field.get(target);
            } catch (Exception e) {
                throw new RuntimeException("Unable to access field '" + fieldName + "' on " + target, e);
            }
        }
    }
}
