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

        // ----- Create Accessor instances via reflection (covers both ctor signatures) -----
        // Constructor that accepts a Field
        Constructor<Accessor> fieldCtor = Accessor.class.getDeclaredConstructor(Field.class);
        fieldCtor.setAccessible(true);
        Accessor fieldAccessor = fieldCtor.newInstance(field);

        // Constructor that accepts a Method
        Constructor<Accessor> methodCtor = Accessor.class.getDeclaredConstructor(Method.class);
        methodCtor.setAccessible(true);
        Accessor methodAccessor = methodCtor.newInstance(method);

        // ----- Verify that getDeclaringClass returns the correct class ----------
        assertEquals("Field accessor should report Sample as declaring class",
                Sample.class, fieldAccessor.getDeclaringClass());

        assertEquals("Method accessor should report Sample as declaring class",
                Sample.class, methodAccessor.getDeclaringClass());
    }
}
