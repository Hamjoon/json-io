package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_15_SBDTest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Create a builder and set an initial collection of classes
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.replaceNotCustomReaderClasses(Arrays.asList(String.class, Integer.class));

        // Use reflection to obtain the internal Set<Class<?>> notCustomReadClasses
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field notCustomField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomField.get(options);

        // Verify that the set contains exactly the classes we added
        assertEquals(2, notCustomSet.size());
        assertTrue(notCustomSet.contains(String.class));
        assertTrue(notCustomSet.contains(Integer.class));

        // Replace the collection with a new one and verify the old entries are cleared
        builder.replaceNotCustomReaderClasses(Collections.singletonList(Double.class));

        // The same Set instance should now contain only the new class
        assertEquals(1, notCustomSet.size());
        assertTrue(notCustomSet.contains(Double.class));
        assertFalse(notCustomSet.contains(String.class));
        assertFalse(notCustomSet.contains(Integer.class));
    }
}
