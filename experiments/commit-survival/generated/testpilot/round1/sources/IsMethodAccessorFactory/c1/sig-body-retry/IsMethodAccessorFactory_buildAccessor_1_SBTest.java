package com.cedarsoftware.io.reflect.factories;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import static org.junit.Assert.*;

public class IsMethodAccessorFactory_buildAccessor_1_SBTest {

    @Test
    public void testBuildAccessor() throws Exception {
        // A simple class with a boolean field (the only type that should produce an accessor)
        // and a non‑boolean field (which should return null).  The boolean field must have a
        // conventional "isX" getter for the IsMethodAccessorFactory to recognise it.
        class Sample {
            public boolean active;
            public int count;

            // Conventional boolean getter – required for the factory to create an accessor.
            public boolean isActive() {
                return active;
            }
        }

        // Obtain the reflective Field objects.
        Field booleanField = Sample.class.getField("active");
        Field intField = Sample.class.getField("count");

        // The factory under test.
        IsMethodAccessorFactory factory = new IsMethodAccessorFactory();

        // Empty map for non‑standard getters – not used by the current implementation.
        Map<Class<?>, Map<String, String>> emptyMap = new HashMap<>();

        // Build accessor for the boolean field – should be non‑null.
        Accessor boolAccessor = factory.buildAccessor(booleanField, emptyMap, "uniqueActive");
        assertNotNull("Accessor should be created for a boolean field with an 'is' getter", boolAccessor);

        // Build accessor for the int field – should be null because the type is not boolean.
        Accessor intAccessor = factory.buildAccessor(intField, emptyMap, "uniqueCount");
        assertNull("Accessor should be null for a non‑boolean field", intAccessor);
    }
}
