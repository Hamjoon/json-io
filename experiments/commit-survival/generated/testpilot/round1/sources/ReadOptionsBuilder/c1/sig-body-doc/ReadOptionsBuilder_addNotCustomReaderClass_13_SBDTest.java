package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#addNotCustomReaderClass(Class)}.
 */
public class ReadOptionsBuilder_addNotCustomReaderClass_13_SBDTest {

    @Test
    public void testAddNotCustomReaderClass() throws Exception {
        // Arrange
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        Class<?> notCustom = Date.class;

        // Act
        builder.addNotCustomReaderClass(notCustom);

        // Use reflection to reach the internal Set that stores the classes
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        Field notCustomSetField = options.getClass().getDeclaredField("notCustomReadClasses");
        notCustomSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomSetField.get(options);

        // Assert
        assertNotNull("The internal not‑custom set should not be null", notCustomSet);
        assertTrue("The class added should be present in the not‑custom set", notCustomSet.contains(notCustom));

        // Adding the same class again must not create duplicates (set semantics)
        builder.addNotCustomReaderClass(notCustom);
        assertEquals("The set size should remain 1 after adding the same class again",
                     1, notCustomSet.size());
    }
}
