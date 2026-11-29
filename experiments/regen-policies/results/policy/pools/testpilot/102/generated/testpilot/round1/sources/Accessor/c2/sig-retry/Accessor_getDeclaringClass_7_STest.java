package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Accessor_getDeclaringClass_7_STest {

    @Test
    public void testGetDeclaringClass() throws Exception {
        // ----- Test fixture -------------------------------------------------
        class Sample {
            private int myField;
            public void myMethod() {}
        }

        // ----- Obtain reflective members ------------------------------------
        Field field = Sample.class.getDeclaredField("myField");
        Method method = Sample.class.getDeclaredMethod("myMethod");

        // ----- Helper to locate a suitable constructor -----------------------
        // The Accessor class in the library does not expose a public constructor
        // that directly takes a Field or a Method.  Instead it has a package‑private
        // constructor whose single parameter is a super‑type of both (e.g. AccessibleObject
        // or Member).  The following utility searches for any constructor that can
        // accept the concrete reflective object we have.
        Constructor<Accessor> findCtor(Class<?> paramType) throws NoSuchMethodException {
            for (Constructor<?> c : Accessor.class.getDeclaredConstructors()) {
                Class<?>[] p = c.getParameterTypes();
                if (p.length == 1 && p[0].isAssignableFrom(paramType)) {
                    @SuppressWarnings("unchecked")
                    Constructor<Accessor> result = (Constructor<Accessor>) c;
                    result.setAccessible(true);
                    return result;
                }
            }
            throw new NoSuchMethodException(
                    "No suitable Accessor constructor for parameter type " + paramType);
        }

        // ----- Create Accessor instances via the discovered constructors -----
        Constructor<Accessor> fieldCtor = findCtor(Field.class);
        Accessor fieldAccessor = fieldCtor.newInstance(field);

        Constructor<Accessor> methodCtor = findCtor(Method.class);
        Accessor methodAccessor = methodCtor.newInstance(method);

        // ----- Verify that getDeclaringClass returns the correct class ----------
        assertEquals("Field accessor should report Sample as declaring class",
                Sample.class, fieldAccessor.getDeclaringClass());

        assertEquals("Method accessor should report Sample as declaring class",
                Sample.class, methodAccessor.getDeclaringClass());
    }
}
