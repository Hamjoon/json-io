package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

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

        // Assert – the accessor can read the default value (0)
        assertEquals(Integer.valueOf(0), accessor.get(sample));

        // Act – use the accessor to write a new value
        accessor.set(sample, 123);

        // Assert – the new value is correctly stored and readable
        assertEquals(Integer.valueOf(123), accessor.get(sample));
    }
}
