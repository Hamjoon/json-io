package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import java.lang.reflect.Field;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the static {@code addPermanentCoercedType} method of {@link ReadOptionsBuilder}.
 */
public class ReadOptionsBuilder_addPermanentCoercedType_3_SDTest {

    @Test
    public void testAddPermanentCoercedType() throws Exception {
        // Arrange – pick two distinct collection classes
        Class<?> source = java.util.ArrayList.class;
        Class<?> destination = java.util.LinkedList.class;

        // Access the private static permanent map so we can clean up after the test
        Field permField = ReadOptionsBuilder.class.getDeclaredField("PERMANENT_COERCED_TYPES");
        permField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Class<?>> permanentMap = (Map<Class<?>, Class<?>>) permField.get(null);

        // Remember any previous mapping for the source class and clear it
        Class<?> previous = permanentMap.remove(source);

        try {
            // Act – add the permanent coercion
            ReadOptionsBuilder.addPermanentCoercedType(source, destination);

            // Build a fresh ReadOptions instance; the builder copies the permanent map
            ReadOptionsBuilder builder = new ReadOptionsBuilder();
            ReadOptions options = builder.build();

            // Retrieve the coerced‑type map from the ReadOptions instance via reflection
            Field coercedField = ReadOptions.class.getDeclaredField("coercedTypes");
            coercedField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Class<?>> coerced = (Map<Class<?>, Class<?>>) coercedField.get(options);

            // Assert – the options contain the newly added coercion
            assertThat("Coerced types should contain the added mapping",
                    coerced, Matchers.hasEntry(source, destination));
        } finally {
            // Cleanup – restore the original state of the permanent map
            if (previous != null) {
                permanentMap.put(source, previous);
            } else {
                permanentMap.remove(source);
            }
        }
    }
}
