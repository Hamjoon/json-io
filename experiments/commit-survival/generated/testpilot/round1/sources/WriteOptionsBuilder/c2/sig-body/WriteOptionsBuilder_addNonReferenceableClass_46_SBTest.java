package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addNonReferenceableClass(Class)}.
 */
public class WriteOptionsBuilder_addNonReferenceableClass_46_SBTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a class and capture the returned builder (fluent API)
        WriteOptionsBuilder returned = builder.addNonReferenceableClass(String.class);

        // Assert: the returned builder is the same instance (method chaining)
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the private 'nonRefClasses' Set
        Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(options);

        // Verify that the set now contains the class we added
        assertTrue("nonRefClasses should contain String.class after addition", nonRefSet.contains(String.class));

        // Verify that passing a null argument results in an exception (as per Convention.throwIfNull)
        try {
            builder.addNonReferenceableClass(null);
            fail("addNonReferenceableClass(null) should have thrown an exception");
        } catch (Exception e) {
            // The exact exception type may be IllegalArgumentException or NullPointerException;
            // we only assert that an exception is thrown.
            assertNotNull("Exception should not be null", e);
        }
    }
}
