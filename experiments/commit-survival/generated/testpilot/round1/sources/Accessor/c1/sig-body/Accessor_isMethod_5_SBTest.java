package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.lang.reflect.Field;

/**
 * Tests for {@link Accessor#isMethod()}.
 */
public class Accessor_isMethod_5_SBTest {

    // Simple bean used for reflection.
    private static class TestBean {
        public String value;

        public String getValue() {
            return value;
        }
    }

    @Test
    public void testIsMethod() throws Exception {
        // Obtain a Method and a Field from the test bean.
        Method getter = TestBean.class.getDeclaredMethod("getValue");
        Field field = TestBean.class.getDeclaredField("value");

        // Create Accessor instances.  The Accessor class provides a constructor that
        // accepts either a Method or a Field (both are AccessibleObject subclasses).
        Accessor methodAccessor = new Accessor(getter);
        Accessor fieldAccessor = new Accessor(field);

        // Verify that the accessor created from a Method reports true,
        // and the accessor created from a Field reports false.
        assertTrue("Accessor created from a Method should report isMethod() == true", methodAccessor.isMethod());
        assertFalse("Accessor created from a Field should report isMethod() == false", fieldAccessor.isMethod());
    }
}
