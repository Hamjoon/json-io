package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNotCustomWrittenClass_37_SBDTest {

    @Test
    public void testAddNotCustomWrittenClass() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a class to the not‑custom‑written list and capture the returned builder
        WriteOptionsBuilder returned = builder.addNotCustomWrittenClass(String.class);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addNotCustomWrittenClass should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, the Set<Class<?>> is stored in a field named
        // 'notCustomWrittenClasses'. Access it via reflection as well.
        Field notCustomSetField = options.getClass().getDeclaredField("notCustomWrittenClasses");
        notCustomSetField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomSetField.get(options);

        // Verify that the class we added is now present in the set
        assertTrue("The not‑custom‑written class set should contain String.class",
                notCustomSet.contains(String.class));
    }
}
