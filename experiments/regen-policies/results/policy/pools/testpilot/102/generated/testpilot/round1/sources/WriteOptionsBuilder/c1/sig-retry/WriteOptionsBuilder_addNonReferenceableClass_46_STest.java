package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonReferenceableClass_46_STest {

    // Simple dummy class used for testing
    private static class Dummy {}

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> clazz = Dummy.class;

        // Act
        WriteOptionsBuilder returned = builder.addNonReferenceableClass(clazz);

        // Assert that the builder is returned (fluent API)
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Build the WriteOptions instance – the non‑referenceable classes are stored there,
        // not directly inside the builder.
        WriteOptions options = builder.build();

        // Use reflection to inspect the internal set that stores non‑referenceable classes
        Field field = WriteOptions.class.getDeclaredField("nonReferenceableClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) field.get(options);

        // Verify the internal collection was created and contains the added class
        assertNotNull("The nonReferenceableClasses set should have been created", nonRefSet);
        assertTrue("The set should contain the class added via addNonReferenceableClass",
                nonRefSet.contains(clazz));
    }
}
