package com.cedarsoftware.io;

import com.cedarsoftware.io.Writers;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_longDateFormat_46_SBTest {

    @Test
    public void testLongDateFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable the long‑date format
        builder.longDateFormat();

        // Build the WriteOptions instance that actually holds the custom writers
        WriteOptions options = builder.build();

        // Assert – the options must now contain a custom writer for java.util.Date
        Map<?, ?> customWriters = findCustomWritersMap(options);
        assertNotNull("Custom writers map should not be null", customWriters);
        assertTrue("Custom writers should contain java.util.Date",
                customWriters.containsKey(java.util.Date.class));

        Object writer = customWriters.get(java.util.Date.class);
        assertNotNull("Writer for java.util.Date should not be null", writer);
        assertEquals("Writer for java.util.Date should be Writers.DateAsLongWriter",
                Writers.DateAsLongWriter.class, writer.getClass());
    }

    /**
     * Uses reflection to locate the private field that holds the custom writers map.
     * The exact field name may differ between library versions, so we look for the
     * first field whose type is assignable to {@code Map}.
     */
    @SuppressWarnings("unchecked")
    private static Map<?, ?> findCustomWritersMap(Object target) throws IllegalAccessException {
        Class<?> cls = target.getClass();
        while (cls != null) {
            for (Field f : cls.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    return (Map<?, ?>) f.get(target);
                }
            }
            cls = cls.getSuperclass();
        }
        fail("Unable to locate the custom writers map inside " + target.getClass().getSimpleName());
        return null; // unreachable
    }
}
