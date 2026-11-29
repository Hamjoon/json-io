package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Tests the {@link Accessor#isPublic()} method.
 */
public class Accessor_isPublic_12_SBTest {

    /** Simple class with members of different visibility for testing. */
    public static class Sample {
        public int publicField;
        private int privateField;

        public void publicMethod() { }
        private void privateMethod() { }
    }

    /** Helper to create an {@link Accessor} for a {@link Field}. */
    private Accessor accessorFor(Field field) {
        // MethodHandle is not needed for this test – pass null.
        MethodHandle mh = null;
        String name = field.getName();
        String type = field.getType().getName();
        boolean isStatic = Modifier.isStatic(field.getModifiers());
        boolean isPublic = Modifier.isPublic(field.getModifiers());
        return new Accessor(field, mh, name, type, isStatic, isPublic);
    }

    /** Helper to create an {@link Accessor} for a {@link Method}. */
    private Accessor accessorFor(Method method) {
        // Field is not applicable for a method – pass null.
        // MethodHandle is not needed for this test – pass null.
        MethodHandle mh = null;
        String name = method.getName();
        String type = method.getReturnType().getName();
        boolean isStatic = Modifier.isStatic(method.getModifiers());
        boolean isPublic = Modifier.isPublic(method.getModifiers());
        return new Accessor(null, mh, name, type, isStatic, isPublic);
    }

    @Test
    public void testIsPublic() throws Exception {
        // ----- field accessors -------------------------------------------------
        Field pubField = Sample.class.getDeclaredField("publicField");
        Field privField = Sample.class.getDeclaredField("privateField");

        Accessor pubFieldAccessor = accessorFor(pubField);
        Accessor privFieldAccessor = accessorFor(privField);

        assertTrue("Accessor for a public field must report isPublic() == true",
                pubFieldAccessor.isPublic());
        assertFalse("Accessor for a private field must report isPublic() == false",
                privFieldAccessor.isPublic());

        // ----- method accessors ------------------------------------------------
        Method pubMethod = Sample.class.getDeclaredMethod("publicMethod");
        Method privMethod = Sample.class.getDeclaredMethod("privateMethod");

        Accessor pubMethodAccessor = accessorFor(pubMethod);
        Accessor privMethodAccessor = accessorFor(privMethod);

        assertTrue("Accessor for a public method must report isPublic() == true",
                pubMethodAccessor.isPublic());
        assertFalse("Accessor for a private method must report isPublic() == false",
                privMethodAccessor.isPublic());
    }
}
