package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Accessor_createMethodAccessor_2_STest {

    // Simple bean used for the test
    public static class TestBean {
        private int value;

        public TestBean() {
            this.value = 0;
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
        // Obtain the private field that the accessor will be based on
        Field field = TestBean.class.getDeclaredField("value");

        // Create the method‑based accessor. The method name supplied is the getter name.
        Accessor accessor = Accessor.createMethodAccessor(field, "getValue", "value");

        // Basic sanity checks
        assertNotNull("Accessor should not be null", accessor);

        // Create a bean instance and verify the accessor can read the default value (0)
        TestBean bean = new TestBean();
        Object initial = accessor.get(bean);
        assertEquals("Initial value read via accessor should be 0", 0, ((Number) initial).intValue());

        // Use the accessor to set a new value and verify the bean reflects the change
        accessor.set(bean, 42);
        assertEquals("Bean's getter should now return 42", 42, bean.getValue());

        // Verify that the accessor reads back the newly set value
        Object afterSet = accessor.get(bean);
        assertEquals("Accessor should read back the value 42", 42, ((Number) afterSet).intValue());
    }
}
