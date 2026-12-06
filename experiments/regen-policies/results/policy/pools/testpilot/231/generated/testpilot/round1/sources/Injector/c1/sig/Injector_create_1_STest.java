package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#create(Field, String)}.
 */
public class Injector_create_1_STest {

    // Simple class with a private field to be injected.
    private static class Target {
        private String secret;
    }

    @Test
    public void testCreate() throws Exception {
        // Arrange: obtain the private field and create an Injector for it.
        Field field = Target.class.getDeclaredField("secret");
        Injector injector = Injector.create(field, "secret");

        // Act: use the injector to set a value on a target instance.
        Target target = new Target();
        String expected = "injected value";
        injector.inject(target, expected);   // Injector is expected to have an inject method.

        // Assert: the private field should now contain the injected value.
        field.setAccessible(true);
        Object actual = field.get(target);
        assertEquals("The field should contain the value set via the Injector", expected, actual);
    }
}
