package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.AccessibleObject;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link Accessor#getActualFieldName()}.
 */
public class Accessor_getActualFieldName_9_STest {

    // Simple class with fields and accessor methods to exercise Accessor logic.
    private static class Sample {
        private int count;
        private boolean active;

        public int getCount() { return count; }
        public boolean isActive() { return active; }
    }

    @Test
    public void testGetActualFieldName() throws Exception {
        // Obtain the private field and its getter method.
        Field countField = Sample.class.getDeclaredField("count");
        Method getCountMethod = Sample.class.getMethod("getCount");

        // Obtain the boolean field and its "is" getter method.
        Field activeField = Sample.class.getDeclaredField("active");
        Method isActiveMethod = Sample.class.getMethod("isActive");

        // Accessor has a non‑public constructor that takes an AccessibleObject.
        Constructor<Accessor> ctor = Accessor.class.getDeclaredConstructor(AccessibleObject.class);
        ctor.setAccessible(true);

        // Create Accessor instances for each reflective element.
        Accessor fieldAccessor = ctor.newInstance(countField);
        Accessor getterAccessor = ctor.newInstance(getCountMethod);
        Accessor booleanFieldAccessor = ctor.newInstance(activeField);
        Accessor booleanGetterAccessor = ctor.newInstance(isActiveMethod);

        // Verify that getActualFieldName returns the underlying field name in all cases.
        assertEquals("count", fieldAccessor.getActualFieldName());
        assertEquals("count", getterAccessor.getActualFieldName());
        assertEquals("active", booleanFieldAccessor.getActualFieldName());
        assertEquals("active", booleanGetterAccessor.getActualFieldName());
    }
}
