package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_setNotCustomWrittenClasses_36_SBDTest {

    @Test
    public void testSetNotCustomWrittenClasses() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // First call – populate with two classes
        Collection<Class<?>> first = Arrays.asList(String.class, Integer.class);
        WriteOptionsBuilder returned = builder.setNotCustomWrittenClasses(first);
        // The method must return the same builder for chaining
        assertSame("setNotCustomWrittenClasses should return the same builder instance", builder, returned);

        // Use reflection to reach the private WriteOptions field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside WriteOptions the collection is called notCustomWrittenClasses (a Set)
        Field notCustomField = options.getClass().getDeclaredField("notCustomWrittenClasses");
        notCustomField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSet = (Set<Class<?>>) notCustomField.get(options);

        // Verify that the set contains exactly the classes we supplied
        assertEquals("The notCustomWrittenClasses set should contain exactly the supplied classes",
                new HashSet<>(first), notCustomSet);

        // Second call – replace the collection with a different one
        Collection<Class<?>> second = Arrays.asList(Double.class);
        builder.setNotCustomWrittenClasses(second);

        // Re‑read the internal set
        @SuppressWarnings("unchecked")
        Set<Class<?>> notCustomSetAfter = (Set<Class<?>>) notCustomField.get(options);

        // The previous entries must have been cleared and only the new class present
        assertEquals("After a second call the set should be replaced, not appended",
                new HashSet<>(second), notCustomSetAfter);
    }
}
