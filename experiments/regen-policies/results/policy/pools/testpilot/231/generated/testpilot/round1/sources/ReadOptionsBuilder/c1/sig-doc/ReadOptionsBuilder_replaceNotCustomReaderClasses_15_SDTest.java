package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_15_SDTest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // First replacement – two classes
        Collection<Class<?>> first = Arrays.asList(String.class, Integer.class);
        builder.replaceNotCustomReaderClasses(first);

        Set<Class<?>> current = getNotCustomReaderClasses(builder);
        assertEquals("After first replace, size should be 2", 2, current.size());
        assertTrue("String.class should be present", current.contains(String.class));
        assertTrue("Integer.class should be present", current.contains(Integer.class));

        // Second replacement – a single different class
        Collection<Class<?>> second = Collections.singletonList(Double.class);
        builder.replaceNotCustomReaderClasses(second);

        current = getNotCustomReaderClasses(builder);
        assertEquals("After second replace, size should be 1", 1, current.size());
        assertTrue("Double.class should be present", current.contains(Double.class));
        assertFalse("String.class should have been removed", current.contains(String.class));
        assertFalse("Integer.class should have been removed", current.contains(Integer.class));
    }

    /**
     * Uses reflection to obtain the internal collection that stores the
     * non‑custom reader classes inside ReadOptionsBuilder.
     */
    @SuppressWarnings("unchecked")
    private Set<Class<?>> getNotCustomReaderClasses(ReadOptionsBuilder builder) throws Exception {
        // The field name in the current json‑io implementation is
        // "notCustomReaderClasses". If the implementation changes, this test
        // will fail, which is appropriate because the contract of the method
        // would have changed.
        Field field = ReadOptionsBuilder.class.getDeclaredField("notCustomReaderClasses");
        field.setAccessible(true);
        return (Set<Class<?>>) field.get(builder);
    }
}
