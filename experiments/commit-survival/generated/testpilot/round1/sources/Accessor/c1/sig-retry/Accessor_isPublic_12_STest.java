package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.*;

public class Accessor_isPublic_12_STest {

    // Simple class with members of different visibility
    private static class Sample {
        public int publicField;
        private int privateField;

        public void publicMethod() {}
        private void privateMethod() {}
    }

    /**
     * Helper that creates an Accessor instance for the supplied {@link AccessibleObject}
     * using reflection.  The {@code Accessor} constructors in json‑io are package‑private,
     * so we locate a suitable constructor (Field, Method, Constructor or the generic
     * {@code AccessibleObject}) and make it accessible.
     */
    private Accessor createAccessor(AccessibleObject ao) throws Exception {
        // First try a constructor that takes the exact concrete type (Field, Method, Constructor)
        for (Constructor<?> c : Accessor.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 1 && params[0].isAssignableFrom(ao.getClass())) {
                c.setAccessible(true);
                return (Accessor) c.newInstance(ao);
            }
        }
        // Fallback: try a constructor that accepts a super‑type (e.g. AccessibleObject)
        for (Constructor<?> c : Accessor.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 1 && params[0].isAssignableFrom(AccessibleObject.class)) {
                c.setAccessible(true);
                return (Accessor) c.newInstance(ao);
            }
        }
        throw new IllegalStateException("No suitable Accessor constructor found");
    }

    @Test
    public void testIsPublic() throws Exception {
        // ----- Fields -----
        Field publicField = Sample.class.getDeclaredField("publicField");
        Field privateField = Sample.class.getDeclaredField("privateField");

        Accessor publicFieldAcc = createAccessor(publicField);
        Accessor privateFieldAcc = createAccessor(privateField);

        assertTrue("public field should be reported as public", publicFieldAcc.isPublic());
        assertFalse("private field should be reported as non‑public", privateFieldAcc.isPublic());

        // ----- Methods -----
        Method publicMethod = Sample.class.getDeclaredMethod("publicMethod");
        Method privateMethod = Sample.class.getDeclaredMethod("privateMethod");

        Accessor publicMethodAcc = createAccessor(publicMethod);
        Accessor privateMethodAcc = createAccessor(privateMethod);

        assertTrue("public method should be reported as public", publicMethodAcc.isPublic());
        assertFalse("private method should be reported as non‑public", privateMethodAcc.isPublic());
    }
}
