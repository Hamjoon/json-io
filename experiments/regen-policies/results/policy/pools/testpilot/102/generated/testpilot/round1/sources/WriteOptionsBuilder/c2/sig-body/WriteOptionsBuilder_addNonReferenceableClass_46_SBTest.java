package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonReferenceableClass_46_SBTest {

    @Test
    public void testAddNonReferenceableClass() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // 1. Verify that a null argument causes an IllegalArgumentException
        try {
            builder.addNonReferenceableClass(null);
            fail("Expected IllegalArgumentException when clazz is null");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // 2. Verify fluent return and that the class is stored internally
        WriteOptionsBuilder returned = builder.addNonReferenceableClass(String.class);
        assertSame("Method should return the same builder instance for chaining", builder, returned);

        try {
            // Access the private 'options' field inside the builder
            Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // Access the private 'nonRefClasses' Set inside the WriteOptions instance
            Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
            nonRefField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(options);

            assertNotNull("nonRefClasses set should not be null", nonRefSet);
            assertTrue("nonRefClasses should contain String.class", nonRefSet.contains(String.class));
        } catch (Exception e) {
            fail("Reflection failed while verifying internal state: " + e);
        }
    }
}
