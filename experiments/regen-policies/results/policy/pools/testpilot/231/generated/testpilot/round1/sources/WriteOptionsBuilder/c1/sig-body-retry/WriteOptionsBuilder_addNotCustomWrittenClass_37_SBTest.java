package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addNotCustomWrittenClass(Class)}.
 */
public class WriteOptionsBuilder_addNotCustomWrittenClass_37_SBTest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: obtain the internal set before any modifications
        Set<Class<?>> initialSet = getNotCustomWrittenClasses(builder);
        int initialSize = initialSet.size();   // may be non‑zero depending on defaults

        // Act: add a class to the not‑custom‑written list
        builder.addNotCustomWrittenClass(String.class);

        // Assert: the class is now present in the internal set and the size grew by one
        Set<Class<?>> afterAddSet = getNotCustomWrittenClasses(builder);
        assertTrue("Set should contain String.class after addNotCustomWrittenClass",
                afterAddSet.contains(String.class));
        assertEquals("Set size should increase by one after adding a new class",
                initialSize + 1, afterAddSet.size());
    }

    /**
     * Uses reflection to obtain the private {@code notCustomWrittenClasses} set from the builder.
     *
     * @param builder the {@link WriteOptionsBuilder} instance
     * @return the internal {@code Set<Class<?>>} holding not‑custom‑written classes
     * @throws Exception if reflection fails
     */
    @SuppressWarnings("unchecked")
    private Set<Class<?>> getNotCustomWrittenClasses(WriteOptionsBuilder builder) throws Exception {
        // WriteOptionsBuilder holds a private field named "options"
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // The options object has a field named "notCustomWrittenClasses"
        Field notCustomField = options.getClass().getDeclaredField("notCustomWrittenClasses");
        notCustomField.setAccessible(true);
        return (Set<Class<?>>) notCustomField.get(options);
    }
}
