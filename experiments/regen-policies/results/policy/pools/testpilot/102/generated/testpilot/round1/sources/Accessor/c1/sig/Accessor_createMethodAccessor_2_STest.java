package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Accessor;
import org.junit.Test;
import java.lang.reflect.Field;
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

        // Assert – the accessor should retrieve the current value via the getter
        assertEquals("initial", accessor.get(sample));

        // Act – use the accessor to set a new value via the corresponding setter method
        // (the accessor implementation discovers the setter automatically)
        accessor.set(sample, "updated");

        // Assert – the underlying object now reflects the new value
        assertEquals("updated", sample.getFoo());
    }
}
