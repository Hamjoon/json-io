package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class IsMethodAccessorFactory_buildAccessor_1_SBTest {

    // Helper class containing fields of different types for reflection
    private static class Sample {
        // boolean field – should trigger creation of an accessor
        private boolean boolField;

        // non‑boolean field – should result in a null accessor
        private int intField;
    }

    @Test
    public void testBuildAccessor() throws Exception {
        // Arrange
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();

        // Obtain Field objects via reflection
        Field booleanField = Sample.class.getDeclaredField("boolField");
        Field intField = Sample.class.getDeclaredField("intField");

        // Act
        Accessor boolAccessor = factory.buildAccessor(booleanField, nonStandardGetters, "uniqueBool");
        Accessor intAccessor = factory.buildAccessor(intField, nonStandardGetters, "uniqueInt");

        // Assert
        // For a boolean field the factory must return a non‑null Accessor
        assertNotNull("Accessor should be created for boolean field", boolAccessor);

        // For a non‑boolean field the factory must return null
        assertNull("Accessor should be null for non‑boolean field", intAccessor);
    }
}
