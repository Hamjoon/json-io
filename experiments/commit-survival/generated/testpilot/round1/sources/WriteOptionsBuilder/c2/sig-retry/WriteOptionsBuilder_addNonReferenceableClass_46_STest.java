package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonReferenceableClass_46_STest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange: create a fresh builder
        WriteOptionsBuilder builder = new WriteOptionsBuilder();

        // Act: add a class that should be treated as non‑referenceable
        builder.addNonReferenceableClass(String.class);
        WriteOptions options = builder.build();

        // Assert: the built options contain the class in its non‑referenceable set
        assertNotNull("WriteOptions should not be null after build()", options);

        // The WriteOptions class does not expose the non‑referenceable set via a public getter,
        // so we obtain it reflectively.
        Field field = WriteOptions.class.getDeclaredField("nonReferenceableClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonReferenceable = (Set<Class<?>>) field.get(options);

        assertNotNull("Non‑referenceable class set should be initialized", nonReferenceable);
        assertTrue("String.class should be registered as non‑referenceable",
                nonReferenceable.contains(String.class));
    }
}
