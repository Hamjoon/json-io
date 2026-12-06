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

        // Act & Assert: the internal set should be empty initially
        Set<Class<?>> initialSet = getNotCustomWrittenClasses(builder);
        assertTrue("Initial notCustomWrittenClasses set should be empty", initialSet.isEmpty());

        // Act: add a class to the not‑custom‑written list
        builder.addNotCustomWrittenClass(String.class);

        // Assert: the class is now present in the internal set
        Set<Class<?>> afterAddSet = getNotCustomWrittenClasses(builder);
        assertTrue("Set should contain String.class after addNotCustomWrittenClass", afterAddSet.contains(String.class));
        assertEquals("Set should contain exactly one element", 1, afterAddSet.size());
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
