package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class Accessor_createFieldAccessor_1_STest {

    // Simple class with a private field to exercise the accessor
    static class Sample {
        private int number;
    }

    @Test
    public void testCreateFieldAccessor() throws Exception {
        // Arrange – create an instance and obtain the private field
        Sample sample = new Sample();
        Field field = Sample.class.getDeclaredField("number");

        // Act – create the accessor for the field
        Accessor accessor = Accessor.createFieldAccessor(field, "number");

        // Use reflection to invoke the accessor's get method (avoids compile‑time
        // dependency on the exact method signature)
        Method getMethod = accessor.getClass().getMethod("get", Object.class);
        Method setMethod = accessor.getClass().getMethod("set", Object.class, Object.class);

        // Assert – the accessor can read the default value (0)
        Object initialValue = getMethod.invoke(accessor, sample);
        assertEquals(Integer.valueOf(0), initialValue);

        // Act – use the accessor to write a new value
        setMethod.invoke(accessor, sample, 123);

        // Assert – the new value is correctly stored and readable
        Object updatedValue = getMethod.invoke(accessor, sample);
        assertEquals(Integer.valueOf(123), updatedValue);
    }
}
