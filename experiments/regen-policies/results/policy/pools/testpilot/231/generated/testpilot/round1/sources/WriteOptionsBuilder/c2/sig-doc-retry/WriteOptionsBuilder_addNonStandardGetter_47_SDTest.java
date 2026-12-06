package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonStandardGetter_47_SDTest {

    // Simple dummy class with a non‑standard getter method.
    public static class Dummy {
        public int getFoo() { return 42; }
    }

    @Test
    public void testAddNonStandardGetter() throws Exception {
        // Arrange – create a fresh builder.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – register a non‑standard getter for Dummy.foo.
        builder.addNonStandardGetter(Dummy.class, "foo", "getFoo");

        // Build the WriteOptions to expose the internal configuration.
        WriteOptions options = builder.build();

        // Use reflection to obtain the private nonStandardGetters map.
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, String>> nonStandardGetters =
                (Map<Class<?>, Map<String, String>>) getPrivateField(options, "nonStandardGetters");

        // Assert – the non‑standard getter map contains the expected entry.
        assertNotNull("Non‑standard getter map should not be null", nonStandardGetters);
        assertTrue("Map should contain entry for Dummy class", nonStandardGetters.containsKey(Dummy.class));

        Map<String, String> fieldMap = nonStandardGetters.get(Dummy.class);
        assertNotNull("Field map for Dummy should not be null", fieldMap);
        assertEquals("Getter method name should be recorded correctly", "getFoo", fieldMap.get("foo"));
    }

    /**
     * Helper that extracts a private field value via reflection.
     */
    private static Object getPrivateField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }
}
