package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.reflect.Field;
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

        // Create a bean instance and use the accessor to set a value
        TestBean bean = new TestBean();
        accessor.set(bean, 123);

        // Use the accessor to retrieve the value and verify it matches what we set
        Object retrieved = accessor.get(bean);
        assertEquals("Accessor should return the value set via setter", 123, retrieved);

        // Additionally verify that the underlying field actually holds the expected value
        field.setAccessible(true);
        assertEquals("Underlying field should contain the same value", 123, field.getInt(bean));
    }
}
