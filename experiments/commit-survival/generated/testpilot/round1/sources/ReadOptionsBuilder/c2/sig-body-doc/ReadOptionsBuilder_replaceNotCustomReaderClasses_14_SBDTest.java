package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_14_SBDTest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Create a builder instance
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // First collection of classes
        Set<Class<?>> firstSet = new HashSet<>(Arrays.asList(String.class, Integer.class));
        builder.replaceNotCustomReaderClasses(firstSet);

        // Verify internal state contains exactly the first set
        Set<Class<?>> internalSet = getNotCustomReadClasses(builder);
        assertEquals("After first replace, internal set should match first collection", firstSet, internalSet);

        // Second collection (different) – should replace the previous contents
        Set<Class<?>> secondSet = Collections.singleton(Double.class);
        builder.replaceNotCustomReaderClasses(secondSet);

        // Verify internal state now contains only the second set
        internalSet = getNotCustomReadClasses(builder);
        assertEquals("After second replace, internal set should match second collection", secondSet, internalSet);
        assertFalse("Previous classes should have been cleared", internalSet.contains(String.class));
        assertFalse("Previous classes should have been cleared", internalSet.contains(Integer.class));

        // Third call with an empty collection – should clear the set completely
        builder.replaceNotCustomReaderClasses(Collections.emptySet());
        internalSet = getNotCustomReadClasses(builder);
        assertTrue("Internal set should be empty after replacing with empty collection", internalSet.isEmpty());
    }

    /**
     * Uses reflection to obtain the private {@code notCustomReadClasses} field from the builder's
     * internal {@code ReadOptions} instance.
     */
    @SuppressWarnings("unchecked")
    private Set<Class<?>> getNotCustomReadClasses(ReadOptionsBuilder builder) throws Exception {
        // Access the private 'options' field inside ReadOptionsBuilder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'notCustomReadClasses' field inside the options object
        Field notCustomField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomField.setAccessible(true);
        return (Set<Class<?>>) notCustomField.get(options);
    }
}
