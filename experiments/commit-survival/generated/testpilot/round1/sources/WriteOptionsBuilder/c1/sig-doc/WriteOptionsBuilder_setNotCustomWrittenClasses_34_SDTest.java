package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_34_SDTest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // First collection of classes
        Collection<Class<?>> first = Arrays.asList(String.class, Integer.class);
        // Verify fluent API (method returns the same builder)
        assertSame("setNotCustomWrittenClasses should return the builder for chaining",
                builder, builder.setNotCustomWrittenClasses(first));

        // Use reflection to obtain the internal collection that stores the classes
        Field field = WriteOptionsBuilder.class.getDeclaredField("notCustomWrittenClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<Class<?>> storedFirst = (Collection<Class<?>>) field.get(builder);

        // The internal collection must contain exactly the classes we supplied
        assertNotNull("Internal collection should not be null after setting", storedFirst);
        assertEquals("Internal collection should contain exactly 2 classes", 2, storedFirst.size());
        assertTrue("Should contain String.class", storedFirst.contains(String.class));
        assertTrue("Should contain Integer.class", storedFirst.contains(Integer.class));

        // Second collection – this should replace the previous one
        Collection<Class<?>> second = Collections.singletonList(Double.class);
        builder.setNotCustomWrittenClasses(second);

        @SuppressWarnings("unchecked")
        Collection<Class<?>> storedSecond = (Collection<Class<?>>) field.get(builder);
        assertNotNull("Internal collection should not be null after second setting", storedSecond);
        assertEquals("Internal collection should contain exactly 1 class after replacement", 1, storedSecond.size());
        assertTrue("Should contain Double.class", storedSecond.contains(Double.class));
        assertFalse("Should no longer contain String.class", storedSecond.contains(String.class));
        assertFalse("Should no longer contain Integer.class", storedSecond.contains(Integer.class));
    }
}
