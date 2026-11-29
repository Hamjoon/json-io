package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_48_STest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add a class that should be treated as non‑referenceable
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(Integer.class);

        // Assert: the builder returns itself (fluent API)
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Build the ReadOptions
        ReadOptions options = builder.build();

        // Use reflection to obtain the internal set of non‑referenceable classes
        Field field = options.getClass().getDeclaredField("nonReferenceableClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonReferenceable = (Set<Class<?>>) field.get(options);

        // Verify that the set contains the class we added
        assertNotNull("The non‑referenceable class set should not be null", nonReferenceable);
        assertTrue("Non‑referenceable classes should contain Integer.class",
                nonReferenceable.contains(Integer.class));
    }
}
