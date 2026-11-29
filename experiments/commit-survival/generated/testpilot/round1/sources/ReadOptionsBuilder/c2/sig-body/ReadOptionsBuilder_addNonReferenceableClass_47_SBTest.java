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

        // Act: add two classes and capture the returned builder (fluent API)
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class)
                                              .addNonReferenceableClass(Integer.class);

        // Assert: the returned builder is the same instance (method chaining)
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, the Set holding non‑referenceable classes is named 'nonRefClasses'
        Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(options);

        // Verify that both classes were added
        assertNotNull("nonRefClasses set should not be null", nonRefSet);
        assertEquals("nonRefClasses set should contain exactly 2 entries", 2, nonRefSet.size());
        assertTrue("nonRefClasses should contain String.class", nonRefSet.contains(String.class));
        assertTrue("nonRefClasses should contain Integer.class", nonRefSet.contains(Integer.class));
    }
}
