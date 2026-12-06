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

    // Simple POJO used for injection testing
    public static class TestClass {
        private String name;

        public String getName() {
            return name;
        }
    }

    @Test
    public void testInject() throws Exception {
        // Arrange – obtain the private field and create an Injector for it
        Field nameField = TestClass.class.getDeclaredField("name");
        Injector injector = new Injector(nameField);
        TestClass instance = new TestClass();

        // Act – inject a compatible value
        injector.inject(instance, "Alice");

        // Assert – the field should now contain the injected value
        assertEquals("Alice", instance.getName());

        // Act & Assert – injecting an incompatible type should result in JsonIoException
        try {
            injector.inject(instance, 123); // int cannot be assigned to String field
            fail("Expected JsonIoException due to type mismatch");
        } catch (JsonIoException e) {
            // Expected path – verify that the cause is an IllegalArgumentException or similar
            assertNotNull(e.getCause());
        }
    }
}
