package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_15_SBTest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Create a builder and set an initial collection of classes
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Collection<Class<?>> first = Arrays.asList(String.class, Integer.class);
        builder.replaceNotCustomReaderClasses(first);

        // Verify that the internal set contains exactly the first collection
        Set<Class<?>> internalSet = getNotCustomReadClasses(builder);
        assertEquals(new HashSet<>(first), internalSet);

        // Replace with a different collection
        Collection<Class<?>> second = Arrays.asList(Double.class, Float.class);
        builder.replaceNotCustomReaderClasses(second);

        // Verify that the previous entries were cleared and only the second collection remains
        internalSet = getNotCustomReadClasses(builder);
        assertEquals(new HashSet<>(second), internalSet);
    }

    /**
     * Uses reflection to obtain the private {@code notCustomReadClasses} set from the builder's
     * internal {@code options} object.
     */
    @SuppressWarnings("unchecked")
    private Set<Class<?>> getNotCustomReadClasses(ReadOptionsBuilder builder) throws Exception {
        // Access the private field 'options' inside ReadOptionsBuilder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The type of 'options' is expected to have a field named 'notCustomReadClasses'
        Field notCustomField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomField.setAccessible(true);
        return (Set<Class<?>>) notCustomField.get(options);
    }
}
