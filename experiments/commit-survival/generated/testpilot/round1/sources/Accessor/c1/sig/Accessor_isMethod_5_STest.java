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

        // The Accessor class in json‑io has a package‑private constructor
        // that takes a Method and a Field.  Use reflection to obtain it.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(Method.class, Field.class);
        ctor.setAccessible(true);

        // Create an Accessor that wraps a Method (field argument is null).
        Accessor methodAccessor = ctor.newInstance(getter, null);
        assertTrue("Accessor should report true when it wraps a Method", methodAccessor.isMethod());

        // Create an Accessor that wraps a Field (method argument is null).
        Accessor fieldAccessor = ctor.newInstance(null, field);
        assertFalse("Accessor should report false when it wraps a Field", fieldAccessor.isMethod());
    }
}
