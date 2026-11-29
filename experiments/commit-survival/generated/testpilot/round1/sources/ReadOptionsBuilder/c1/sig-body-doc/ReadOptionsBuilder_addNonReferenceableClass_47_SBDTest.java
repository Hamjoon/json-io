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
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class to the non‑referenceable list and capture the returned builder
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class);

        // Assert: the method returns the same builder (fluent API)
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, there should be a Set<Class<?>> called 'nonRefClasses'
        Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefClasses = (Set<Class<?>>) nonRefField.get(options);

        // Verify that the set now contains the class we added and that its size is exactly 1
        assertNotNull("nonRefClasses set should not be null", nonRefClasses);
        assertEquals("nonRefClasses should contain exactly one entry", 1, nonRefClasses.size());
        assertTrue("nonRefClasses should contain String.class", nonRefClasses.contains(String.class));
    }
}
