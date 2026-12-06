package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import com.cedarsoftware.io.WriteOptions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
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

        // Assert: obtain the internal set of non‑referenceable classes.
        // The WriteOptions class may expose this via a getter or keep it in a private field.
        // We first try a public getter; if it does not exist we fall back to reflection on the field.
        Set<Class<?>> nonRefSet;
        try {
            Method getter = WriteOptions.class.getMethod("getNonReferenceableClasses");
            //noinspection unchecked
            nonRefSet = (Set<Class<?>>) getter.invoke(options);
        } catch (NoSuchMethodException ignored) {
            // No public getter – access the private field directly.
            Field field = WriteOptions.class.getDeclaredField("nonReferenceableClasses");
            field.setAccessible(true);
            //noinspection unchecked
            nonRefSet = (Set<Class<?>>) field.get(options);
        }

        assertNotNull("The nonReferenceableClasses set should not be null", nonRefSet);
        assertTrue("The set should contain the class added via addNonReferenceableClass",
                nonRefSet.contains(targetClass));
    }
}
