package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_addNonReferenceableClass_48_SBDTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange: create a fresh builder
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Act: add classes and verify the builder is returned for chaining
        ReadOptionsBuilder returned = builder.addNonReferenceableClass(String.class);
        assertSame("addNonReferenceableClass should return the same builder for chaining",
                builder, returned);

        // add a second class before building
        builder.addNonReferenceableClass(Integer.class);

        // Build the options object
        ReadOptions options = builder.build();

        // Use reflection to obtain the internal set that stores non‑referenceable classes
        Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(options);

        // Assert: the set contains the classes we added
        assertNotNull("nonRefClasses set should not be null", nonRefSet);
        assertTrue("nonRefClasses should contain String.class after addition",
                nonRefSet.contains(String.class));
        assertTrue("nonRefClasses should contain Integer.class after addition",
                nonRefSet.contains(Integer.class));
    }
}
