package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link ReadOptionsBuilder#addNonReferenceableClass(Class)}.
 */
public class ReadOptionsBuilder_addNonReferenceableClass_47_SBDTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange: create a fresh builder and obtain the current non‑referenceable set
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Access the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, there is a Set<Class<?>> called 'nonRefClasses'
        Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefClasses = (Set<Class<?>>) nonRefField.get(options);

        // Record the size before adding our class
        int sizeBefore = nonRefClasses.size();

        // Act: add a class to the non‑referenceable list and capture the returned builder
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Verify that the set now contains the class we added
        assertTrue("nonRefClasses should contain String.class", nonRefClasses.contains(String.class));

        // Verify that the size increased by exactly one
        assertEquals("nonRefClasses size should increase by one after adding a new class",
                     sizeBefore + 1, nonRefClasses.size());
    }
}
