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
public class WriteOptionsBuilder_addNonReferenceableClass_48_SBDTest {

    // Simple dummy class used for testing
    private static class DummyClass {}

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Add a class and verify it is stored internally
        builder.addNonReferenceableClass(DummyClass.class);

        // Access the private 'options' field inside WriteOptionsBuilder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Access the private 'nonRefClasses' Set inside the options object
        Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(options);

        // The set must contain the class we added
        assertTrue("nonRefClasses should contain DummyClass", nonRefSet.contains(DummyClass.class));

        // Verify that passing a null argument results in an exception (as per Convention.throwIfNull)
        try {
            builder.addNonReferenceableClass(null);
            fail("Expected an exception when adding a null class");
        } catch (Exception e) {
            // The exact exception type may vary (NullPointerException or IllegalArgumentException)
            assertThat(e, Matchers.anyOf(
                    Matchers.instanceOf(NullPointerException.class),
                    Matchers.instanceOf(IllegalArgumentException.class)));
        }
    }
}
