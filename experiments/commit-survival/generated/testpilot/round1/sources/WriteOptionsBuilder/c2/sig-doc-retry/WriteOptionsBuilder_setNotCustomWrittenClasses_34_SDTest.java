package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_34_SDTest {

    /**
     * Retrieves the internal {@code notCustomWrittenClasses} collection from a {@link WriteOptions}
     * instance via reflection. This is used because the public accessor method is not available
     * in the version of the library under test.
     *
     * @param opts the {@link WriteOptions} instance
     * @return the set of classes that were configured as “not custom written”
     */
    private static Set<Class<?>> getNotCustomWrittenClasses(WriteOptions opts) {
        try {
            Field field = WriteOptions.class.getDeclaredField("notCustomWrittenClasses");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Class<?>> value = (Set<Class<?>>) field.get(opts);
            return value;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access notCustomWrittenClasses field", e);
        }
    }

    @Test
    public void testSetNotCustomWrittenClasses() {
        // First set of classes
        Collection<Class<?>> first = Arrays.asList(String.class, Integer.class);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        builder.setNotCustomWrittenClasses(first);
        WriteOptions opts = builder.build();

        // Verify that the first collection is stored correctly
        assertThat(getNotCustomWrittenClasses(opts),
                containsInAnyOrder(String.class, Integer.class));

        // Replace with a different collection
        Collection<Class<?>> second = Arrays.asList(Double.class);
        builder.setNotCustomWrittenClasses(second);
        opts = builder.build();

        // Verify that the previous collection has been replaced
        assertThat(getNotCustomWrittenClasses(opts),
                contains(Double.class));

        // Ensure the old classes are no longer present
        assertFalse(getNotCustomWrittenClasses(opts).contains(String.class));
        assertFalse(getNotCustomWrittenClasses(opts).contains(Integer.class));
    }
}
