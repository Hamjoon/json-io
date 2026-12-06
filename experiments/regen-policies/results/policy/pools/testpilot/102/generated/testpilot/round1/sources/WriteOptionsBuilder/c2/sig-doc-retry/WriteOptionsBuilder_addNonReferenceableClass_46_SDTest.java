package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonReferenceableClass_46_SDTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a class that should be treated as non‑referenceable
        builder.addNonReferenceableClass(String.class);
        WriteOptions options = builder.build();

        // Assert: the built WriteOptions must contain the class in its
        //         non‑referenceable set.
        assertNotNull("WriteOptions should not be null", options);

        // Use reflection to obtain the (possibly package‑private) set of
        // non‑referenceable classes from WriteOptions.
        Field field = WriteOptions.class.getDeclaredField("nonReferenceableClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) field.get(options);

        assertNotNull("Non‑referenceable class set should be initialized", nonRefSet);
        assertTrue("String.class should be registered as non‑referenceable",
                nonRefSet.contains(String.class));
    }
}
