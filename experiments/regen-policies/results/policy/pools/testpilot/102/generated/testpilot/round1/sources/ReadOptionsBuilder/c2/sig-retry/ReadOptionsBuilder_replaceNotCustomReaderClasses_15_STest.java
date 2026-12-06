package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_15_STest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Create a builder and populate it with an initial set of classes
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // Use explicit generic type to avoid inference issues with Class literals
        builder.addNotCustomReaderClasses(Arrays.<Class<?>>asList(String.class, Integer.class));

        // Replace the internal collection with a new one
        List<Class<?>> replacement = Arrays.asList(List.class, java.util.Map.class);
        builder.replaceNotCustomReaderClasses(replacement);

        // Use reflection to obtain the private field that stores the classes
        Field field = ReadOptionsBuilder.class.getDeclaredField("notCustomReaderClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<Class<?>> stored = (Collection<Class<?>>) field.get(builder);

        // Verify that the stored collection exactly matches the replacement list
        assertEquals("The size of the stored collection should match the replacement list",
                replacement.size(), stored.size());
        assertTrue("The stored collection should contain all replacement classes",
                stored.containsAll(replacement));

        // Now replace with null – the builder should treat this as an empty collection
        builder.replaceNotCustomReaderClasses(null);
        @SuppressWarnings("unchecked")
        Collection<Class<?>> afterNull = (Collection<Class<?>>) field.get(builder);
        assertTrue("Replacing with null should result an empty collection", afterNull.isEmpty());
    }
}
