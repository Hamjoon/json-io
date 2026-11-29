package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_36_SDTest {

    // Dummy classes used for testing
    private static class A {}
    private static class B {}
    private static class C {}

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // First call – add two classes
        Collection<Class<?>> first = Arrays.asList(A.class, B.class);
        builder.setNotCustomWrittenClasses(first);

        Set<Class<?>> internal = getNotCustomWrittenClasses(builder);
        assertEquals("Builder should contain exactly two classes after first call", 2, internal.size());
        assertTrue("Builder should contain class A", internal.contains(A.class));
        assertTrue("Builder should contain class B", internal.contains(B.class));

        // Second call – replace with a single different class
        Collection<Class<?>> second = Collections.singleton(C.class);
        builder.setNotCustomWrittenClasses(second);

        internal = getNotCustomWrittenClasses(builder);
        assertEquals("Builder should contain exactly one class after second call", 1, internal.size());
        assertTrue("Builder should contain class C", internal.contains(C.class));
        assertFalse("Builder should no longer contain class A", internal.contains(A.class));
        assertFalse("Builder should no longer contain class B", internal.contains(B.class));
    }

    /**
     * Uses reflection to obtain the private {@code notCustomWrittenClasses} field from the
     * {@link WriteOptions} instance produced by the {@link WriteOptionsBuilder}. This avoids
     * reliance on any public getter that may not exist.
     */
    @SuppressWarnings("unchecked")
    private static Set<Class<?>> getNotCustomWrittenClasses(WriteOptionsBuilder builder) throws Exception {
        // Build the WriteOptions instance – this contains the actual field we need to inspect
        Object writeOptions = builder.build();

        // The field is named "notCustomWrittenClasses" inside WriteOptions
        Field field = writeOptions.getClass().getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        return (Set<Class<?>>) field.get(writeOptions);
    }
}
