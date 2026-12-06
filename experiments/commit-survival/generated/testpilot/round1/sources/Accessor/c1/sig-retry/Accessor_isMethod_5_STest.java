package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#isMethod()}.
 */
public class Accessor_isMethod_5_STest {

    // Simple bean used to obtain a Method and a Field for the test.
    public static class SampleBean {
        private String value = "test";

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testIsMethod() throws Exception {
        // Obtain a Method and a Field from the SampleBean class.
        Method getter = SampleBean.class.getMethod("getValue");
        Field field = SampleBean.class.getDeclaredField("value");

        // The Accessor class in json‑io provides package‑private constructors
        // that accept either a Method or a Field (but not both).  Use reflection
        // to obtain the appropriate constructor for each case.
        Constructor<Accessor> methodCtor = Accessor.class.getDeclaredConstructor(Method.class);
        Constructor<Accessor> fieldCtor  = Accessor.class.getDeclaredConstructor(Field.class);
        methodCtor.setAccessible(true);
        fieldCtor.setAccessible(true);

        // Create an Accessor that wraps a Method.
        Accessor methodAccessor = methodCtor.newInstance(getter);
        assertTrue("Accessor should report true when it wraps a Method", methodAccessor.isMethod());

        // Create an Accessor that wraps a Field.
        Accessor fieldAccessor = fieldCtor.newInstance(field);
        assertFalse("Accessor should report false when it wraps a Field", fieldAccessor.isMethod());
    }
}
