package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonReferenceableClass_48_STest {

    // Simple class used for testing
    private static class DummyClass {}

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange: create a fresh builder (using the public constructor – the static builder()
        // method is not present in the version of the library used for this test)
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add DummyClass as a non‑referenceable class and build the options
        builder.addNonReferenceableClass(DummyClass.class);
        WriteOptions options = builder.build();

        // Assert: the resulting WriteOptions must contain DummyClass in its non‑referenceable set
        assertNotNull("WriteOptions should not be null", options);

        // The exact accessor name for the non‑referenceable class set differs between
        // library versions. Use reflection to obtain it in a version‑agnostic way.
        Set<?> nonReferenceableSet;
        try {
            Method getter = options.getClass().getMethod("getNonReferenceableClasses");
            //noinspection unchecked
            nonReferenceableSet = (Set<?>) getter.invoke(options);
        } catch (NoSuchMethodException e) {
            // Fallback for older versions where the method is named differently
            Method getter = options.getClass().getMethod("getNonReferenceableClassSet");
            //noinspection unchecked
            nonReferenceableSet = (Set<?>) getter.invoke(options);
        }

        assertTrue("Non‑referenceable classes should contain DummyClass",
                nonReferenceableSet.contains(DummyClass.class));
    }
}
