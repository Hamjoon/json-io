package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Date;
import java.util.Set;

import static org.junit.Assert.*;

public class WriteOptionsBuilder_addNonReferenceableClass_46_SBDTest {

    @Test
    public void testAddNonReferenceableClass() throws Exception {
        // Arrange
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        Class<?> clazz = Date.class; // any class to be marked as non‑referenceable

        // Act
        WriteOptionsBuilder returned = builder.addNonReferenceableClass(clazz);

        // Assert that the builder is returned for chaining
        assertSame("addNonReferenceableClass should return the same builder instance", builder, returned);

        // Use reflection to inspect the private 'options' field inside the builder
        Field optionsField = WriteOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        Object options = optionsField.get(builder);

        // Inside WriteOptions, the set of non‑referenceable classes is stored in 'nonRefClasses'
        Field nonRefField = options.getClass().getDeclaredField("nonRefClasses");
        nonRefField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Set<Class<?>> nonRefSet = (Set<Class<?>>) nonRefField.get(options);

        // Verify that the class we added is present in the set
        assertTrue("The class should be present in the non‑referenceable set", nonRefSet.contains(clazz));
    }
}
