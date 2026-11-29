package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_14_SBTest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Create a builder and set an initial collection of classes
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceNotCustomReaderClasses(Arrays.asList(String.class, Integer.class));

        // Use reflection to obtain the internal ReadOptions instance
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Obtain the notCustomReadClasses collection from the ReadOptions instance
        Field notCustomField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomField.get(options);

        // Verify that the initial classes are present
        Set<Class<?>> expectedInitial = new HashSet<>(Arrays.asList(String.class, Integer.class));
        assertEquals("Initial notCustomReadClasses should contain String and Integer", expectedInitial, notCustomSet);

        // Replace with a new collection containing only Double.class
        builder.replaceNotCustomReaderClasses(Collections.singletonList(Double.class));

        // Re‑fetch the set after replacement (the same Set instance is reused, but its contents should have changed)
        @SuppressWarnings("unchecked")
        Set<Class<?>> afterReplaceSet = (Set<Class<?>>) notCustomField.get(options);

        // Verify that the set now contains only Double.class and nothing else
        Set<Class<?>> expectedAfterReplace = Collections.singleton(Double.class);
        assertEquals("After replacement, notCustomReadClasses should contain only Double", expectedAfterReplace, afterReplaceSet);
    }
}
