package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;

/**
 * Tests the {@code WriteOptionsBuilder#longDateFormat()} method.
 * The method should register a custom writer for {@code java.util.Date}
 * that writes the date as a long (epoch milliseconds).  The test verifies
 * that the internal map of custom writers contains an entry for {@code Date.class}
 * whose value is an instance of the expected writer class.
 */
public class WriteOptionsBuilder_longDateFormat_44_SBTest {

    @Test
    public void testLongDateFormat() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – enable the long‑date format option
        builder.longDateFormat();

        // Retrieve the internal map that holds custom writers.
        // The field name is not part of the public API, so we use reflection.
        // WriteOptionsBuilder stores the map in a field named either
        // "customWriters" or "customWrittenClasses".  We try both.
        Map<?, ?> customWriters = (Map<?, ?>) getFieldValue(builder, "customWriters");
        if (customWriters == null) {
            customWriters = (Map<?, ?>) getFieldValue(builder, "customWrittenClasses");
        }

        // Assert – the map must exist and contain the Date entry
        assertNotNull("The internal custom writers map should not be null", customWriters);
        assertTrue("The custom writers map should contain an entry for java.util.Date",
                customWriters.containsKey(Date.class));

        // Verify that the writer associated with Date.class is the expected type
        Object writer = customWriters.get(Date.class);
        assertNotNull("The writer for Date.class should not be null", writer);
        // The writer class is Writers.DateAsLongWriter – we check the simple name.
        assertThat("Writer for Date should be DateAsLongWriter",
                writer.getClass().getSimpleName(), equalTo("DateAsLongWriter"));
    }

    /**
     * Utility method that uses reflection to read a (possibly private) field
     * from the given object.  Returns {@code null} if the field does not exist.
     */
    private static Object getFieldValue(Object target, String fieldName) {
        Class<?> cls = target.getClass();
        while (cls != null) {
            try {
                Field f = cls.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(target);
            } catch (NoSuchFieldException ignored) {
                // Continue searching in superclass
                cls = cls.getSuperclass();
            } catch (IllegalAccessException e) {
                throw new RuntimeException("Unable to access field '" + fieldName + "'", e);
            }
        }
        return null; // field not found
    }
}
