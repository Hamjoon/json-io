package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonReferenceableClass_48_STest {

    @Test
    public void testAddNonReferenceableClass() {
        // Arrange – create a builder and add a class that should be treated as non‑referenceable
        WriteOptionsBuilder builder = WriteOptionsBuilder.builder();
        builder.addNonReferenceableClass(String.class);

        // Act – build the WriteOptions instance
        Object writeOptions = builder.build();   // the concrete type is WriteOptions

        // Assert – the internal set of non‑referenceable classes contains the class we added
        try {
            Field field = writeOptions.getClass().getDeclaredField("nonReferenceableClasses");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<Class<?>> nonRefSet = (Set<Class<?>>) field.get(writeOptions);
            assertNotNull("nonReferenceableClasses set should not be null", nonRefSet);
            assertTrue("Set should contain String.class", nonRefSet.contains(String.class));
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to access nonReferenceableClasses field: " + e);
        }
    }
}
