package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_replaceNotCustomReaderClasses_15_SBTest {

    @Test
    public void testReplaceNotCustomReaderClasses() throws Exception {
        // Create a builder and set an initial collection of classes
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        List<Class<?>> initial = Arrays.asList(String.class, Integer.class);
        builder.replaceNotCustomReaderClasses(initial);

        // Replace with a new collection
        List<Class<?>> replacement = Arrays.asList(Long.class, Double.class);
        builder.replaceNotCustomReaderClasses(replacement);

        // Use reflection to obtain the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, obtain the private 'notCustomReadClasses' collection
        Field notCustomField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<Class<?>> notCustom = (Collection<Class<?>>) notCustomField.get(options);

        // Verify that the collection now contains exactly the replacement classes
        assertEquals("The notCustomReadClasses collection should contain exactly two elements", 2, notCustom.size());
        assertTrue("The collection should contain Long.class", notCustom.contains(Long.class));
        assertTrue("The collection should contain Double.class", notCustom.contains(Double.class));
        assertFalse("The collection should no longer contain String.class", notCustom.contains(String.class));
        assertFalse("The collection should no longer contain Integer.class", notCustom.contains(Integer.class));
    }
}
