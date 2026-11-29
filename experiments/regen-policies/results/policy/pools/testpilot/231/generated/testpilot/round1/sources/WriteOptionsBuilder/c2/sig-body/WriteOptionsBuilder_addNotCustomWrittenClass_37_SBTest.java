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

        // Act: add a class to the not‑custom‑written list
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(String.class);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addNotCustomWrittenClass should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object there should be a Set<Class<?>> called 'notCustomWrittenClasses'
        Field setField = options.getClass().getDeclaredField("notCustomWrittenClasses");
        setField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) setField.get(options);

        // Verify that the set now contains the class we added and that its size is exactly 1
        assertNotNull("The notCustomWrittenClasses set should not be null", notCustomSet);
        assertEquals("The notCustomWrittenClasses set should contain exactly one entry", 1, notCustomSet.size());
        assertTrue("The notCustomWrittenClasses set should contain String.class", notCustomSet.contains(String.class));
    }
}
