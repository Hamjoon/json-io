package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import java.util.*;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_14_SDTest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Create a builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // First collection of classes to register
        List<Class<?>> first = Arrays.asList(String.class, Integer.class);
        builder.replaceNotCustomReaderClasses(first);

        // Verify that the internal collection now contains exactly the first classes
        Collection<?> internal = getInternalNotCustomReaderClasses(builder);
        assertEquals("Initial replace should store exactly two classes", 2, internal.size());
        assertTrue(internal.contains(String.class));
        assertTrue(internal.contains(Integer.class));

        // Second collection – should replace the previous one entirely
        List<Class<?>> second = Collections.singletonList(Double.class);
        builder.replaceNotCustomReaderClasses(second);

        // Verify that the internal collection now contains only the second class
        internal = getInternalNotCustomReaderClasses(builder);
        assertEquals("Second replace should store exactly one class", 1, internal.size());
        assertTrue(internal.contains(Double.class));
        assertFalse("Old class should have been removed after replace", internal.contains(String.class));
        assertFalse("Old class should have been removed after replace", internal.contains(Integer.class));
    }

    /**
     * Helper that uses reflection to obtain the private collection that holds the
     * not‑custom‑reader classes inside ReadOptionsBuilder. The field name is
     * inferred from the source code of the library (it is called
     * {@code notCustomReaderClasses}).
     */
    @SuppressWarnings("unchecked")
    private static Collection<Class<?>> getInternalNotCustomReaderClasses(ReadOptionsBuilder builder) throws Exception {
        Field field = ReadOptionsBuilder.class.getDeclaredField("notCustomReaderClasses");
        field.setAccessible(true);
        return (Collection<Class<?>>) field.get(builder);
    }
}
