package com.cedarsoftware.io;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_15_SDTest {

    @Test
    public void testReplaceNotCustomReaderClasses() {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // First replacement – two classes
        Collection<Class<?>> first = Arrays.asList(String.class, Integer.class);
        builder.replaceNotCustomReaderClasses(first);

        Set<Class<?>> current = builder.build().getNotCustomReaderClasses();
        assertEquals("After first replace, size should be 2", 2, current.size());
        assertTrue("String.class should be present", current.contains(String.class));
        assertTrue("Integer.class should be present", current.contains(Integer.class));

        // Second replacement – a single different class
        Collection<Class<?>> second = Collections.singletonList(Double.class);
        builder.replaceNotCustomReaderClasses(second);

        current = builder.build().getNotCustomReaderClasses();
        assertEquals("After second replace, size should be 1", 1, current.size());
        assertTrue("Double.class should be present", current.contains(Double.class));
        assertFalse("String.class should have been removed", current.contains(String.class));
        assertFalse("Integer.class should have been removed", current.contains(Integer.class));
    }
}
