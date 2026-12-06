package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_14_STest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // First replacement – a collection with two classes
        List<Class<?>> first = Arrays.asList(String.class, java.util.List.class);
        builder.replaceNotCustomReaderClasses(first);

        // Use reflection to obtain the internal collection
        Field field = ReadOptionsBuilder.class.getDeclaredField("notCustomReaderClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> internalSet = (Set<Class<?>>) field.get(builder);

        // Verify that the internal set matches the first collection
        assertEquals("Internal set should contain exactly the two classes from the first call",
                2, internalSet.size());
        assertTrue(internalSet.contains(String.class));
        assertTrue(internalSet.contains(java.util.List.class));

        // Second replacement – a collection with a single different class
        List<Class<?>> second = Collections.singletonList(Integer.class);
        builder.replaceNotCustomReaderClasses(second);

        // Re‑read the internal collection after the second call
        @SuppressWarnings("unchecked")
        Set<Class<?>> internalSetAfterSecond = (Set<Class<?>>) field.get(builder);

        // Verify that the previous entries have been replaced
        assertEquals("Internal set should now contain exactly one class after replacement",
                1, internalSetAfterSecond.size());
        assertTrue("Internal set should contain Integer.class after replacement",
                internalSetAfterSecond.contains(Integer.class));
        assertFalse("Internal set should no longer contain String.class after replacement",
                internalSetAfterSecond.contains(String.class));
        assertFalse("Internal set should no longer contain List.class after replacement",
                internalSetAfterSecond.contains(java.util.List.class));
    }
}
