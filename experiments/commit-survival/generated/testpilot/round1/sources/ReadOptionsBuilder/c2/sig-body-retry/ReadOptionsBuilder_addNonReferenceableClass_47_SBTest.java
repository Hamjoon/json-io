package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_47_SBTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Capture the initial size of the non‑referenceable set (the builder may pre‑populate it)
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);
        Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> initialSet = (Set<Class<?>>) nonRefField.get(options);
        int initialSize = initialSet != null ? initialSet.size() : 0;

        // Act: add two classes and capture the returned builder (fluent API)
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class)
                                              .addNonReferenceableClass(Integer.class);

        // Assert: the returned builder is the same instance (method chaining)
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Retrieve the set again after the additions
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(options);

        // Verify that both classes were added
        assertNotNull("nonRefClasses set should not be null", nonRefSet);
        assertTrue("nonRefClasses should contain String.class", nonRefSet.contains(String.class));
        assertTrue("nonRefClasses should contain Integer.class", nonRefSet.contains(Integer.class));

        // Verify that the set grew by exactly two entries (if it was initially empty) or at least two entries total
        int expectedSize = initialSize + 2;
        assertEquals("nonRefClasses set should contain exactly the newly added classes", expectedSize, nonRefSet.size());
    }
}
