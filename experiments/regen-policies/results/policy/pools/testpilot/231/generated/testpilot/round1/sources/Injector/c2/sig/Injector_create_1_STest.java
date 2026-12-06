package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.JsonIoException;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link Injector#create(Field, String)}.
 */
public class Injector_create_1_STest {

    // Simple class used for reflection in the test
    private static class Sample {
        private String hidden;
    }

    @Test
    public void testCreate() throws Exception {
        // Arrange – obtain the private field we want to inject into
        Field field = Sample.class.getDeclaredField("hidden");
        assertNotNull("Field should be found", field);

        // Act – create the Injector for that field
        Injector injector = Injector.create(field, "hidden");
        assertNotNull("Injector.create should return a non‑null Injector", injector);

        // Use the injector to set a value on a new instance
        Sample instance = new Sample();
        String expected = "injected value";

        // The Injector API in Json‑io provides an inject(Object target, Object value) method
        injector.inject(instance, expected);

        // Assert – the private field now holds the injected value
        field.setAccessible(true);
        Object actual = field.get(instance);
        assertEquals("The field should contain the value supplied via the Injector", expected, actual);
    }
}
