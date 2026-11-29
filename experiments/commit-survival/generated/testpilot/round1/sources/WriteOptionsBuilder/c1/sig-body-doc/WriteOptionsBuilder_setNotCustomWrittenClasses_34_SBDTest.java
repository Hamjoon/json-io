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
     * Helper that uses reflection to obtain the private
     * {@code notCustomWrittenClasses} field from a {@link WriteOptions}
     * instance.  The field is a {@code Set<Class<?>>}.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNotCustomWrittenClasses(WriteOptions options) throws Exception {
        // WriteOptions holds the set in a field named "notCustomWrittenClasses".
        java.lang.reflect.Field field = WriteOptions.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        return (Set<Class<?>>) field.get(options);
    }
}
