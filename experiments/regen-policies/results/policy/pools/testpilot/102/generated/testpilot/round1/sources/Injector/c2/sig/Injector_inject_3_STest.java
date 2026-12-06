package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#inject(Object, Object)}.
 */
public class Injector_inject_3_STest {

    /** Simple POJO with a private field to be injected. */
    public static class Sample {
        private String secret;

        public String getSecret() {
            return secret;
        }
    }

    @Test
    public void testInject() throws Exception {
        // Arrange: create a Sample instance and obtain its private field.
        Sample target = new Sample();
        Field secretField = Sample.class.getDeclaredField("secret");

        // The Injector is constructed with the reflective Field.
        Injector injector = new Injector(secretField);

        // Act: inject a value into the private field.
        injector.inject(target, "injected-value");

        // Assert: the private field now holds the injected value.
        assertEquals("injected-value", target.getSecret());
    }
}
