package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonReferenceableClass_46_SDTest {

    /** Simple class used for the test – any class will do. */
    static class Dummy {}

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Build the options, adding Dummy as a non‑referenceable class.
        WriteOptionsBuilder builder = new WriteOptionsBuilder();   // use the public constructor
        builder.addNonReferenceableClass(Dummy.class);
        WriteOptions options = builder.build();

        // Retrieve the internal set via reflection (the field is private).
        Field field = WriteOptions.class.getDeclaredField("nonReferenceableClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) field.get(options);

        // Verify that the set exists and contains the class we added.
        assertNotNull("The non‑referenceable class set should not be null", nonRefSet);
        assertTrue("The set should contain the Dummy class added via addNonReferenceableClass",
                nonRefSet.contains(Dummy.class));
    }
}
