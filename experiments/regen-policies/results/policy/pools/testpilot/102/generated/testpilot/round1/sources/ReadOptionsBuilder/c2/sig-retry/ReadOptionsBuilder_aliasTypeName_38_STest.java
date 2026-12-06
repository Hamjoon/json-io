package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReadOptionsBuilder#aliasTypeName(String, String)}.
 */
public class ReadOptionsBuilder_aliasTypeName_38_STest {

    /** Simple class used for aliasing in the test. */
    public static class Dummy {}

    /**
     * Retrieves the private {@code aliasMap} field from a {@link ReadOptions} instance
     * using reflection. This avoids a direct dependency on a public accessor that may
     * not exist in all library versions.
     *
     * @param options the {@code ReadOptions} instance
     * @return the alias map contained in the options (never {@code null})
     * @throws RuntimeException if the field cannot be accessed
     */
    @SuppressWarnings("unchecked")
    private static Map<String, String> getAliasMapViaReflection(ReadOptions options) {
        try {
            Field field = ReadOptions.class.getDeclaredField("aliasMap");
            field.setAccessible(true);
            Object value = field.get(options);
            return (Map<String, String>) value;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access aliasMap field in ReadOptions", e);
        }
    }

    @Test
    public void testAliasTypeName() {
        // Arrange: create a builder and define an alias for Dummy
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        String alias = "MyAlias";
        String typeName = Dummy.class.getName();

        // Act: register the alias and build the options
        ReadOptionsBuilder returned = builder.aliasTypeName(alias, typeName);
        ReadOptions options = builder.build();

        // Assert: the builder returns itself for fluent usage
        assertSame("aliasTypeName should return the same builder instance for chaining", builder, returned);

        // Assert: the alias map inside the built ReadOptions contains the expected entry
        Map<String, String> aliasMap = getAliasMapViaReflection(options);
        assertNotNull("Alias map should not be null", aliasMap);
        assertEquals("Alias map should contain the correct type name for the alias",
                typeName, aliasMap.get(alias));
    }
}
