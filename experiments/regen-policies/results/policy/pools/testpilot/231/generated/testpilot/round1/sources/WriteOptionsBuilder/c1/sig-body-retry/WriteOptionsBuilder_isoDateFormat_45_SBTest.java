package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Map;

/**
 * Tests the {@code isoDateFormat()} method of {@link WriteOptionsBuilder}.
 * The method should register a custom writer for {@link java.util.Date}
 * (the {@code Writers.DateAsLongWriter} implementation).
 */
public class WriteOptionsBuilder_isoDateFormat_45_SBTest {

    @Test
    public void testIsoDateFormat() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act
        builder.isoDateFormat();

        // Assert – locate the internal map that holds custom writers.
        Map<?, ?> customWriters = null;
        for (Field field : WriteOptionsBuilder.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(field.getType())) {
                field.setAccessible(true);
                Object value = field.get(builder);
                if (value instanceof Map) {
                    Map<?, ?> map = (Map<?, ?>) value;
                    if (map.containsKey(Date.class)) {
                        customWriters = map;
                        break;
                    }
                }
            }
        }

        assertNotNull("The custom writers map should contain an entry for java.util.Date", customWriters);
        Object writer = customWriters.get(Date.class);
        assertNotNull("A writer should be registered for java.util.Date", writer);
        // The writer class is an inner class of Writers named DateAsLongWriter.
        assertThat(writer.getClass().getSimpleName(), Matchers.equalTo("DateAsLongWriter"));
    }
}
