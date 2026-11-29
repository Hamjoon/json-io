package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_14_SBDTest {

    @Test
    public void testAddNotCustomReaderClass() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, the Set holding the classes is named 'notCustomReadClasses'
        Field notCustomSetField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomSetField.get(options);

        // Capture the initial size (the builder may pre‑populate the set with defaults)
        int initialSize = notCustomSet.size();

        // Act: add a class to the not‑custom list
        builder.addNotCustomReaderClass(String.class);

        // Assert: the set now contains the added class and its size increased by one
        assertNotNull("The not‑custom set should not be null", notCustomSet);
        assertTrue("The set should contain String.class", notCustomSet.contains(String.class));
        assertEquals("The set size should have increased by one", initialSize + 1, notCustomSet.size());

        // Act again: add a second class to verify chaining works
        builder.addNotCustomReaderClass(Integer.class);

        // The same Set instance should now contain both classes and its size increased by another one
        assertEquals("The set size should have increased by two total", initialSize + 2, notCustomSet.size());
        assertTrue("The set should contain Integer.class", notCustomSet.contains(Integer.class));
        assertTrue("The set should still contain String.class", notCustomSet.contains(String.class));
    }
}
