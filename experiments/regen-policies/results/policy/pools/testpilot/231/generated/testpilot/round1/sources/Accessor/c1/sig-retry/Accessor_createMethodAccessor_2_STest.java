package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Accessor_createMethodAccessor_2_STest {

    // Simple bean used for the test
    public static class Bean {
        private int value;

        public Bean(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }
    }

    @Test
    public void testCreateMethodAccessor() throws Exception {
        // Arrange – create a bean instance and obtain the private field
        Bean bean = new Bean(42);
        Field field = Bean.class.getDeclaredField("value");

        // Act – create an accessor that uses the getter method "getValue"
        Accessor accessor = Accessor.createMethodAccessor(field, "getValue", "value");

        // Assert – accessor should not be null
        assertNotNull("Accessor should be created", accessor);

        // The accessor should be able to read the value via the getter method
        // (the current Accessor API provides a `read` method for getting values)
        Object read = accessor.read(bean);
        assertEquals("Accessor should return the bean's value via getter",
                42, ((Integer) read).intValue());

        // The accessor should also be able to write the value via the setter method
        // (the current Accessor API provides a `write` method for setting values)
        accessor.write(bean, 99);
        assertEquals("Bean's value should be updated via accessor's setter",
                99, bean.getValue());
    }
}
