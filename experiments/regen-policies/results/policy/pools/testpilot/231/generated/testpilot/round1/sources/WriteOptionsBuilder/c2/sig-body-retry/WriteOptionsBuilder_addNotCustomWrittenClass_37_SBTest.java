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

        // Verify that the set is not null and contains the class we added
        assertNotNull("The notCustomWrittenClasses set should not be null", notCustomSet);
        assertTrue("The notCustomWrittenClasses set should contain String.class", notCustomSet.contains(String.class));

        // The builder may pre‑populate the set with default classes; ensure the size is at least 1
        assertTrue("The notCustomWrittenClasses set should contain at least one entry", notCustomSet.size() >= 1);
    }
}
