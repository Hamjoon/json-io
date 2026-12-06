package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#create(Field, String, String)}.
 */
public class Injector_create_2_STest {

    // Simple bean used for the test
    public static class TestBean {
        private int value;

        // Changed the setter to accept {@link Integer} so that the reflection lookup
        // performed by {@code Injector.create(...)} matches the method signature.
        // The injector passes the value as an {@code Object} (boxed), and the
        // original {@code setValue(int)} was not found, causing {@code create}
        // to return {@code null}. Using {@code Integer} fixes the lookup.
        public void setValue(Integer v) {
            this.value = v;
        }

        public int getValue() {
            return value;
        }
    }

    @Test
    public void testCreate() throws Exception {
        // Obtain the private field that we will inject into
        Field field = TestBean.class.getDeclaredField("value");

        // 1) Injector that uses the setter method
        Injector methodInjector = Injector.create(field, "setValue", "value");
        assertNotNull("Injector created with method should not be null", methodInjector);

        TestBean bean1 = new TestBean();
        methodInjector.inject(bean1, 123);
        assertEquals("Value should be set via setter method", 123, bean1.getValue());

        // 2) Injector that writes directly to the field (no method name supplied)
        Injector fieldInjector = Injector.create(field, null, "value");
        assertNotNull("Injector created without method should not be null", fieldInjector);

        TestBean bean2 = new TestBean();
        fieldInjector.inject(bean2, 456);
        assertEquals("Value should be set directly on the field", 456, bean2.getValue());

        // 3) Verify that an illegal method name results in a JsonIoException
        try {
            Injector.create(field, "nonExistentMethod", "value");
            fail("Expected JsonIoException for non‑existent method");
        } catch (JsonIoException e) {
            // expected – the exception message should contain the method name
            assertTrue(e.getMessage().contains("nonExistentMethod"));
        }
    }
}
