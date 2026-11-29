package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

public class Accessor_isPublic_12_SBDTest {

    @Test
    public void testIsPublic() throws Exception {
        // Sample class with a mix of public and private members
        class Sample {
            public int publicField;
            private String privateField;

            public void publicMethod() {}
            private void privateMethod() {}
        }

        // ----- Public field -----
        Field publicField = Sample.class.getDeclaredField("publicField");
        Accessor publicFieldAccessor = createAccessor(publicField);
        assertTrue("Public field should be reported as public", publicFieldAccessor.isPublic());

        // ----- Private field -----
        Field privateField = Sample.class.getDeclaredField("privateField");
        Accessor privateFieldAccessor = createAccessor(privateField);
        assertFalse("Private field should be reported as non‑public", privateFieldAccessor.isPublic());

        // ----- Public method -----
        Method publicMethod = Sample.class.getDeclaredMethod("publicMethod");
        Accessor publicMethodAccessor = createAccessor(publicMethod);
        assertTrue("Public method should be reported as public", publicMethodAccessor.isPublic());

        // ----- Private method -----
        Method privateMethod = Sample.class.getDeclaredMethod("privateMethod");
        Accessor privateMethodAccessor = createAccessor(privateMethod);
        assertFalse("Private method should be reported as non‑public", privateMethodAccessor.isPublic());
    }

    /**
     * Helper that builds an {@link Accessor} for a {@link Field}.
     */
    private Accessor createAccessor(Field field) throws IllegalAccessException {
        MethodHandle handle = MethodHandles.lookup().unreflect(field);
        return new Accessor(
                field,
                handle,
                field.getName(),
                field.getType().getName(),
                Modifier.isStatic(field.getModifiers()),
                Modifier.isFinal(field.getModifiers()));
    }

    /**
     * Helper that builds an {@link Accessor} for a {@link Method}.
     * The {@code field} argument of the {@code Accessor} constructor is not used for method
     * accessors, so we pass {@code null}.
     */
    private Accessor createAccessor(Method method) throws IllegalAccessException {
        MethodHandle handle = MethodHandles.lookup().unreflect(method);
        return new Accessor(
                null,                       // no backing field for a method accessor
                handle,
                method.getName(),
                method.getReturnType().getName(),
                Modifier.isStatic(method.getModifiers()),
                Modifier.isFinal(method.getModifiers()));
    }
}
