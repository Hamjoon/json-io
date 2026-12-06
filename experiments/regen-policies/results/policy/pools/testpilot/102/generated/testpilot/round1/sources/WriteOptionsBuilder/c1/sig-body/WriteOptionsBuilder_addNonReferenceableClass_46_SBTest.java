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
    public void testAddNonReferenceableClass() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // -----------------------------------------------------------------
        // 1) Normal usage – the class should be stored in the internal set.
        // -----------------------------------------------------------------
        builder.addNonReferenceableClass(String.class);

        try {
            // Access the private 'options' field inside WriteOptionsBuilder
            Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
            optionsField.setAccessible(true);
            Object options = optionsField.get(builder);

            // Inside the options object there is a Set<Class<?>> called 'nonRefClasses'
            Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
            nonRefField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(options);

            assertTrue("The non‑referenceable class set should contain String.class",
                    nonRefSet.contains(String.class));
        } catch (Exception e) {
            fail("Reflection failed while verifying internal state: " + e);
        }

        // ---------------------------------------------------------------
        // 2) Null argument – the method must reject null and throw an exception.
        // ---------------------------------------------------------------
        try {
            builder.addNonReferenceableClass(null);
            fail("Expected an exception when passing null to addNonReferenceableClass");
        } catch (Exception e) {
            // Convention.throwIfNull throws IllegalArgumentException (or a subclass)
            assertTrue("Exception should be IllegalArgumentException for null argument",
                    e instanceof IllegalArgumentException);
        }
    }
}
