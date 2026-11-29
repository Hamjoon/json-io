package com.cedarsoftware.io.reflect;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Accessor_createMethodAccessor_2_STest {

    // Simple POJO used for the test
    public static class Sample {
        private String foo;

        public Sample(String foo) {
            this.foo = foo;
        }

        public String getFoo() {
            return foo;
        }

        public void setFoo(String foo) {
            this.foo = foo;
        }
    }

    @Test
    public void testCreateMethodAccessor() throws Exception {
        // Arrange – create a Sample instance and obtain the Field object for "foo"
        Sample sample = new Sample("initial");
        Field field = Sample.class.getDeclaredField("foo");

        // Act – create a method‑based accessor that uses the getter "getFoo"
        Accessor accessor = Accessor.createMethodAccessor(field, "getFoo", "foo");

        // -----------------------------------------------------------------
        // The Accessor API in the current library version does not expose
        // public get(...) / set(...) methods directly (they may be named
        // differently or have package‑private visibility).  To keep the test
        // independent of the exact method names we invoke them via reflection.
        // -----------------------------------------------------------------

        // Retrieve the current value via the accessor's getter method
        Method getter = accessor.getClass().getMethod("get", Object.class);
        Object current = getter.invoke(accessor, sample);
        assertEquals("initial", current);

        // Use the accessor's setter method to change the value
        Method setter = accessor.getClass().getMethod("set", Object.class, Object.class);
        setter.invoke(accessor, sample, "updated");

        // Verify that the underlying object now reflects the new value
        assertEquals("updated", sample.getFoo());
    }
}
