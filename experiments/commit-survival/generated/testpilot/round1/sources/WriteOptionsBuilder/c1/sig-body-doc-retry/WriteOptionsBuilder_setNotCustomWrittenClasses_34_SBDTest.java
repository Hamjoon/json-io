package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;
import java.util.*;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_34_SBDTest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // -----------------------------------------------------------------
        // 1. Initialise the builder with a first collection of classes.
        // -----------------------------------------------------------------
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        List<Class<?>> first = Arrays.asList(String.class, Integer.class);
        builder.setNotCustomWrittenClasses(first);

        // Build the options and verify the collection was stored.
        WriteOptions opts1 = builder.build();
        Set<Class<?>> stored1 = getNotCustomWrittenClasses(opts1);
        assertThat(stored1, containsInAnyOrder(String.class, Integer.class));

        // -----------------------------------------------------------------
        // 2. Call the method again with a different collection.
        //    The previous collection must be cleared and replaced.
        // -----------------------------------------------------------------
        List<Class<?>> second = Collections.singletonList(Double.class);
        builder.setNotCustomWrittenClasses(second);

        WriteOptions opts2 = builder.build();
        Set<Class<?>> stored2 = getNotCustomWrittenClasses(opts2);
        assertThat(stored2, contains(Double.class));
        // Ensure the old entries are no longer present.
        assertFalse(stored2.contains(String.class));
        assertFalse(stored2.contains(Integer.class));
    }

    /**
     * Helper that obtains the {@code notCustomWrittenClasses} collection from a {@link WriteOptions}
     * instance.  The implementation of {@code WriteOptions} may expose this data via a public
     * getter or a private field; this helper tries the getter first and falls back to field
     * access if necessary.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNotCustomWrittenClasses(WriteOptions options) throws Exception {
        // Try the public getter first (the API provides it in recent versions).
        try {
            java.lang.reflect.Method getter = WriteOptions.class.getMethod("getNotCustomWrittenClasses");
            return (Set<Class<?>>) getter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // No public getter – fall back to direct field access.
        }

        // Fallback: the field name used in older versions of json‑io.
        java.lang.reflect.Field field = WriteOptions.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        return (Set<Class<?>>) field.get(options);
    }
}
