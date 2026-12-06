package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import java.util.Arrays;
import java.util.Collection;
import java.util.Set;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_36_SBTest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Create a builder instance
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // First collection – should be stored
        Collection<Class<?>> first = Arrays.asList(String.class);
        builder.setNotCustomWrittenClasses(first);

        // Use reflection to reach the internal Set<Class<?>> notCustomWrittenClasses
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field notCustomField = options.getClass().getDeclaredField("notCustomWrittenClasses");
        notCustomField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomField.get(options);

        // Verify that the first collection was added
        assertEquals(1, notCustomSet.size());
        assertTrue(notCustomSet.contains(String.class));

        // Second collection – should replace the first one
        Collection<Class<?>> second = Arrays.asList(Integer.class, Double.class);
        builder.setNotCustomWrittenClasses(second);

        // Re‑read the internal set after the second call
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSetAfter = (Set<Class<?>>) notCustomField.get(options);

        // Verify that the set now contains only the second collection's classes
        assertEquals(2, notCustomSetAfter.size());
        assertTrue(notCustomSetAfter.contains(Integer.class));
        assertTrue(notCustomSetAfter.contains(Double.class));
        assertFalse(notCustomSetAfter.contains(String.class));
    }
}
