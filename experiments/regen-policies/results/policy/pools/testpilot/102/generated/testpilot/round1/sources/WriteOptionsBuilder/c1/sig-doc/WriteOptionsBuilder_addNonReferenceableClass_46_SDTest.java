package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import org.junit.Test;

import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonReferenceableClass_46_SDTest {

    /** Simple class used for the test – any class will do. */
    static class Dummy {}

    @Test
    public void testAddNonReferenceableClass() {
        // Build the options, adding Dummy as a non‑referenceable class.
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();
        builder.addNonReferenceableClass(Dummy.class);
        WriteOptions options = builder.build();

        // Try to obtain the set via a public accessor; if that fails, fall back to reflection.
        Set<Class<?>> nonRefSet = null;
        try {
            // In recent json‑io versions WriteOptions exposes this method.
            nonRefSet = options.getNonReferenceableClasses();
        } catch (Throwable ignored) {
            // No public accessor – use the internal Accessor infrastructure.
        }

        if (nonRefSet == null) {
            AccessorFactory accessorFactory = new AccessorFactory();
            Accessor accessor = accessorFactory.getAccessor(
                    options.getClass(),
                    "nonReferenceableClasses",   // field name inside WriteOptions
                    true);                      // force access even if private
            @SuppressWarnings("unchecked")
            Set<Class<?>> retrieved = (Set<Class<?>>) accessor.get(options);
            nonRefSet = retrieved;
        }

        // Verify that the set exists and contains the class we added.
        assertNotNull("The non‑referenceable class set should not be null", nonRefSet);
        assertTrue("The set should contain the Dummy class added via addNonReferenceableClass",
                nonRefSet.contains(Dummy.class));
    }
}
