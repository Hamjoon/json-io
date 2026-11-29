package com.cedarsoftware.io.reflect;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Accessor_createMethodAccessor_2_STest {

    // Simple bean used for the test
    public static class TestBean {
        private int value;

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }
    }

    @Test
    public void testCreateMethodAccessor() throws Exception {
        // Obtain the private field that the accessor will be based on
        Field field = TestBean.class.getDeclaredField("value");

        // Create an accessor that uses the public getter/setter methods
        Accessor accessor = Accessor.createMethodAccessor(field, "getValue", "value");

        // Verify that the accessor is not null
        assertNotNull("Accessor should be created", accessor);

        // Use reflection to invoke the accessor's set method (handles any visibility)
        Method setMethod = accessor.getClass().getDeclaredMethod("set", Object.class, Object.class);
        setMethod.setAccessible(true);
        setMethod.invoke(accessor, new TestBean(), 123);

        // Use reflection to invoke the accessor's get method
        Method getMethod = accessor.getClass().getDeclaredMethod("get", Object.class);
        getMethod.setAccessible(true);
        Object retrieved = getMethod.invoke(accessor, new TestBean());

        // Verify the value returned by the accessor matches what we set
        assertEquals("Accessor should return the value set via setter", 123, ((Number) retrieved).intValue());

        // Additionally verify that the underlying field actually holds the expected value
        TestBean bean = new TestBean();
        setMethod.invoke(accessor, bean, 456);
        field.setAccessible(true);
        assertEquals("Underlying field should contain the same value", 456, field.getInt(bean));
    }
}
