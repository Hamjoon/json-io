package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Constructor;

/**
 * Tests the {@link Accessor#retrieve(Object)} method.
 */
public class Accessor_retrieve_3_STest {

    // Simple bean with a private field to be accessed via Accessor
    private static class TestBean {
        private final int secret = 42;
    }

    @Test
    public void testRetrieve() throws Exception {
        // Arrange – obtain the private field and create an Accessor for it
        Field field = TestBean.class.getDeclaredField("secret");
        field.setAccessible(true);

        // The Accessor class in json‑io provides a constructor that accepts a Field.
        // If the constructor signature changes, we fall back to any accessible constructor
        // that takes a single java.lang.reflect.AccessibleObject (Field or Method).
        Constructor<?> ctor;
        try {
            ctor = Accessor.class.getDeclaredConstructor(Field.class);
        } catch (NoSuchMethodException e) {
            // Look for a generic AccessibleObject constructor
            ctor = Accessor.class.getDeclaredConstructor(java.lang.reflect.AccessibleObject.class);
        }
        ctor.setAccessible(true);
        Accessor accessor = (Accessor) ctor.newInstance(field);

        // Act – retrieve the value from a bean instance
        TestBean bean = new TestBean();
        Object result = accessor.retrieve(bean);

        // Assert – the retrieved value must equal the field's value (42)
        assertNotNull("retrieve should not return null", result);
        assertTrue("retrieve should return an Integer", result instanceof Integer);
        assertEquals("The value retrieved via Accessor is incorrect", 42, ((Integer) result).intValue());
    }
}
