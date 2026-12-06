package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Injector_create_2_STest {

    // Simple bean used for the test
    public static class SampleBean {
        private String foo;

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public String getFoo() {
            return foo;
        }
    }

    @Test
    public void testCreate() throws Exception {
        // Obtain the private field "foo"
        Field field = SampleBean.class.getDeclaredField("foo");

        // -----------------------------------------------------------------
        // 1) Injector that uses the setter method (methodName != null)
        // -----------------------------------------------------------------
        // NOTE: Injector.create expects the arguments in the order
        // (Field field, String name, String methodName)
        Injector setterInjector = Injector.create(field, "foo", "setFoo");
        assertNotNull("Injector created with setter should not be null", setterInjector);

        SampleBean beanWithSetter = new SampleBean();
        setterInjector.inject(beanWithSetter, "valueViaSetter");
        assertEquals("valueViaSetter", beanWithSetter.getFoo());

        // -----------------------------------------------------------------
        // 2) Injector that accesses the field directly (methodName == null)
        // -----------------------------------------------------------------
        Injector fieldInjector = Injector.create(field, "foo", null);
        assertNotNull("Injector created for direct field access should not be null", fieldInjector);

        SampleBean beanWithField = new SampleBean();
        fieldInjector.inject(beanWithField, "valueViaField");
        assertEquals("valueViaField", beanWithField.getFoo());

        // -----------------------------------------------------------------
        // 3) Verify that an illegal method name results in a JsonIoException
        // -----------------------------------------------------------------
        try {
            Injector badInjector = Injector.create(field, "foo", "nonExistentMethod");
            // If we get here, the injector was created, but it should fail on injection
            SampleBean beanBad = new SampleBean();
            badInjector.inject(beanBad, "shouldFail");
            fail("Expected JsonIoException due to missing method");
        } catch (JsonIoException e) {
            // Expected path – the injector could not find the method and wrapped the reflection error.
            assertTrue(e.getMessage().contains("nonExistentMethod"));
        }
    }
}
