package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_47_SBDTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange: create a fresh builder and initialise its non‑referenceable set with a mutable collection
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .withNonReferenceableClasses(new HashSet<>());   // make the internal set mutable

        // Act: add a class that should be treated as non‑referenceable
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class);

        // Verify that the builder returns itself for fluent chaining
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Build the ReadOptions instance
        ReadOptions options = builder.build();

        // Use reflection to access the internal nonRefClasses set (it is package‑private in the library)
        Field field = options.getClass().getDeclaredField("nonRefClasses");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefClasses = (Set<Class<?>>) field.get(options);

        // Assert that the set contains the class we added
        assertNotNull("nonRefClasses set should not be null", nonRefClasses);
        assertTrue("nonRefClasses should contain String.class after addition", nonRefClasses.contains(String.class));

        // Also verify that adding another class works and both are present
        builder.addNonReferenceableClass(Integer.class);
        options = builder.build();
        field = options.getClass().getDeclaredField("nonRefClasses");
        field.setAccessible(true);
        nonRefClasses = (Set<Class<?>>) field.get(options);
        assertTrue("nonRefClasses should contain Integer.class after second addition", nonRefClasses.contains(Integer.class));
        assertTrue("nonRefClasses should still contain String.class", nonRefClasses.contains(String.class));
    }
}
