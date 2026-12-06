package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class IsMethodAccessorFactory_buildAccessor_1_SBTest {

    @Test
    public void testBuildAccessor() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // A simple class with a Boolean field (which should get an accessor)
        // and a non‑Boolean field (which should not).
        class Sample {
            private Boolean active;          // use wrapper type for compatibility
            private int count;

            // The conventional "is" getter for the Boolean field.
            public Boolean isActive() {
                return active;
            }
        }

        Field boolField = Sample.class.getDeclaredField("active");
        Field intField = Sample.class.getDeclaredField("count");

        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        // The map of non‑standard getters is not used by the current implementation,
        // but we provide an empty one to satisfy the method signature.
        Map<Class<?>, Map<String, String>> nonStandardGetters = new HashMap<>();

        // ----- Act -----------------------------------------------------------
        Accessor boolAccessor = factory.buildAccessor(boolField, nonStandardGetters, "uniqueActive");
        Accessor intAccessor = factory.buildAccessor(intField, nonStandardGetters, "uniqueCount");

        // ----- Assert --------------------------------------------------------
        // For the Boolean field we expect a non‑null accessor.
        assertNotNull("Accessor for Boolean field should not be null", boolAccessor);

        // The accessor created by Accessor.createMethodAccessor stores the underlying
        // java.lang.reflect.Method in a private field named "method".  We use reflection
        // to verify that the method name matches the expected "isActive".
        Method accessorMethod = (Method) boolAccessor.getClass()
                .getDeclaredField("method")
                .get(boolAccessor);
        assertEquals("Method name should be the conventional 'is' getter",
                "isActive", accessorMethod.getName());

        // For a non‑Boolean field the factory should return null.
        assertNull("Accessor for non‑Boolean field should be null", intAccessor);
    }
}
