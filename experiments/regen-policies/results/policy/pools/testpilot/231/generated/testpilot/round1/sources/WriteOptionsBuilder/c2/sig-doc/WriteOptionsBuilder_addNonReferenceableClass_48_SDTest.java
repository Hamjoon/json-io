package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonReferenceableClass_48_SDTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange: create a builder and a class to mark as non‑referenceable
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> targetClass = String.class;   // any concrete class works

        // Act: add the class and build the options
        builder.addNonReferenceableClass(targetClass);
        WriteOptions options = builder.build();

        // Assert: the internal set of non‑referenceable classes contains the target class.
        // The WriteOptions class does not expose this set publicly, so we use reflection.
        Field field = WriteOptions.class.getDeclaredField("nonReferenceableClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) field.get(options);

        assertNotNull("The nonReferenceableClasses set should not be null", nonRefSet);
        assertTrue("The set should contain the class added via addNonReferenceableClass",
                nonRefSet.contains(targetClass));
    }
}
