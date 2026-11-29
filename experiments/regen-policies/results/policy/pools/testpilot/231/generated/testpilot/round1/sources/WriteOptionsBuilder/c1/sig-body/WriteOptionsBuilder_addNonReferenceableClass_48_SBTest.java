package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link WriteOptionsBuilder#addNonReferenceableClass(Class)}.
 */
public class WriteOptionsBuilder_addNonReferenceableClass_48_SBTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange – create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act – add a concrete class
        builder.addNonReferenceableClass(String.class);

        // Use reflection to reach the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside the options object, retrieve the 'nonRefClasses' Set
        Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefClasses = (Set<Class<?>>) nonRefField.get(options);

        // Assert – the set now contains the class we added
        assertTrue("nonRefClasses should contain String.class after addition", nonRefClasses.contains(String.class));

        // Verify that a null argument is rejected with the expected exception/message
        try {
            builder.addNonReferenceableClass(null);
            fail("Expected an exception when adding a null class");
        } catch (Exception e) {
            // Convention.throwIfNull typically throws IllegalArgumentException or NullPointerException.
            // We accept any RuntimeException that carries the expected message.
            assertThat(e, Matchers.instanceOf(RuntimeException.class));
            assertThat(e.getMessage(), Matchers.containsString("clazz cannot be null"));
        }
    }
}
