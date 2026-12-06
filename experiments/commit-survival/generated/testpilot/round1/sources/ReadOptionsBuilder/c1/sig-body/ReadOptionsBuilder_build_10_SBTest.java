package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.List;

/**
 * Tests that {@link ReadOptionsBuilder#build()} returns a {@link ReadOptions}
 * instance whose collection fields are made unmodifiable.
 */
public class ReadOptionsBuilder_build_10_SBTest {

    @Test
    public void testBuild() throws Exception {
        // Build the options using the builder.
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions options = builder.build();

        // Verify that each collection field in the resulting ReadOptions
        // throws UnsupportedOperationException when a mutating operation is attempted.
        Class<?> roClass = options.getClass();
        for (Field field : roClass.getDeclaredFields()) {
            field.setAccessible(true);
            Object value = field.get(options);
            if (value instanceof Map) {
                @SuppressWarnings("unchecked")
                Map<Object, Object> map = (Map<Object, Object>) value;
                try {
                    map.put("testKey", "testValue");
                    fail("Map field '" + field.getName() + "' should be unmodifiable");
                } catch (UnsupportedOperationException expected) {
                    // expected – the map is unmodifiable
                }
            } else if (value instanceof Set) {
                @SuppressWarnings("unchecked")
                Set<Object> set = (Set<Object>) value;
                try {
                    set.add("testElement");
                    fail("Set field '" + field.getName() + "' should be unmodifiable");
                } catch (UnsupportedOperationException expected) {
                    // expected – the set is unmodifiable
                }
            } else if (value instanceof List) {
                @SuppressWarnings("unchecked")
                List<Object> list = (List<Object>) value;
                try {
                    list.add("testElement");
                    fail("List field '" + field.getName() + "' should be unmodifiable");
                } catch (UnsupportedOperationException expected) {
                    // expected – the list is unmodifiable
                }
            }
        }
    }
}
