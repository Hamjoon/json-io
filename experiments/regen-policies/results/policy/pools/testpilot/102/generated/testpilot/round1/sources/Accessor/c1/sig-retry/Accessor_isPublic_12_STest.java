package com.cedarsoftware.io.reflect;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Accessor_isPublic_12_STest {

    /**
     * Helper that obtains an {@link Accessor} for a {@link Field} using the
     * static factory methods that exist in the current version of json‑io.
     * The method signature has changed across versions, so we look for the
     * available overloads via reflection.
     */
    private static Accessor accessorFor(Field field) {
        try {
            // First try the original signature: Accessor.get(Field)
            Method m = Accessor.class.getMethod("get", Field.class);
            return (Accessor) m.invoke(null, field);
        } catch (NoSuchMethodException ignored) {
            // Newer versions expose a boolean flag to force accessibility:
            // Accessor.get(Field, boolean)
            try {
                Method m = Accessor.class.getMethod("get", Field.class, boolean.class);
                return (Accessor) m.invoke(null, field, true);
            } catch (Exception e) {
                throw new RuntimeException("Unable to obtain Accessor for field", e);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to obtain Accessor for field", e);
        }
    }

    /**
     * Helper that obtains an {@link Accessor} for a {@link Method} using the
     * static factory methods that exist in the current version of json‑io.
     */
    private static Accessor accessorFor(Method method) {
        try {
            // First try the original signature: Accessor.get(Method)
            Method m = Accessor.class.getMethod("get", Method.class);
            return (Accessor) m.invoke(null, method);
        } catch (NoSuchMethodException ignored) {
            // Newer versions expose a boolean flag to force accessibility:
            // Accessor.get(Method, boolean)
            try {
                Method m = Accessor.class.getMethod("get", Method.class, boolean.class);
                return (Accessor) m.invoke(null, method, true);
            } catch (Exception e) {
                throw new RuntimeException("Unable to obtain Accessor for method", e);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to obtain Accessor for method", e);
        }
    }

    @Test
    public void testIsPublic() throws Exception {
        // Sample class with members of different visibility
        class Sample {
            public int publicField;
            private int privateField;

            public void publicMethod() {}
            private void privateMethod() {}
        }

        // Obtain reflective objects
        Field publicField = Sample.class.getDeclaredField("publicField");
        Field privateField = Sample.class.getDeclaredField("privateField");
        Method publicMethod = Sample.class.getDeclaredMethod("publicMethod");
        Method privateMethod = Sample.class.getDeclaredMethod("privateMethod");

        // Create Accessor instances using the reflective helpers above
        Accessor publicFieldAccessor = accessorFor(publicField);
        Accessor privateFieldAccessor = accessorFor(privateField);
        Accessor publicMethodAccessor = accessorFor(publicMethod);
        Accessor privateMethodAccessor = accessorFor(privateMethod);

        // Verify isPublic() behaviour
        assertTrue("Public field should be reported as public", publicFieldAccessor.isPublic());
        assertFalse("Private field should be reported as non‑public", privateFieldAccessor.isPublic());
        assertTrue("Public method should be reported as public", publicMethodAccessor.isPublic());
        assertFalse("Private method should be reported as non‑public", privateMethodAccessor.isPublic());
    }
}
