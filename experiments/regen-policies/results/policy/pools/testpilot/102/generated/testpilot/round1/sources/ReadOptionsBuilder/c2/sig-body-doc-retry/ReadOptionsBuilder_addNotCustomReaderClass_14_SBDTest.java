package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNotCustomReaderClass_14_SBDTest {

    @Test
    public void testAddNotCustomReaderClass() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, the Set<Class<?>> is stored in 'notCustomReadClasses'
        Field notCustomSetField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomSetField.get(options);

        // Capture the initial size – the builder may pre‑populate the set with defaults
        int initialSize = notCustomSet.size();

        // Act – add a class and verify the method returns the same builder (chaining)
        ReadOptionsBuilder returned = builder.addNotCustomReaderClass(String.class);
        assertSame("addNotCustomReaderClass should return the same builder for chaining", builder, returned);

        // Assert that the class we added is present in the set
        assertTrue("The not‑custom reader class list should contain String.class after addition",
                notCustomSet.contains(String.class));

        // Add another class to ensure the set can hold multiple entries
        builder.addNotCustomReaderClass(Integer.class);
        assertTrue("The not‑custom reader class list should contain Integer.class after addition",
                notCustomSet.contains(Integer.class));

        // Verify that the set size increased by exactly two (the two distinct classes we added)
        assertEquals("The not‑custom reader class list should contain exactly two new entries",
                initialSize + 2, notCustomSet.size());
    }
}
