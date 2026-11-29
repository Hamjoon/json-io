package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link Injector#getDisplayName()}.
 */
public class Injector_getDisplayName_7_STest {

    // Simple class used for reflection in the test
    private static class Sample {
        public int value;

        public void doSomething() { /* no‑op */ }
    }

    @Test
    public void testGetDisplayName() throws Exception {
        // ----- Test with a field injector -----
        Field field = Sample.class.getDeclaredField("value");

        // Injector has a constructor that accepts a Field.
        Constructor<Injector> fieldCtor = Injector.class.getDeclaredConstructor(Field.class);
        fieldCtor.setAccessible(true);
        Injector fieldInjector = fieldCtor.newInstance(field);

        String fieldDisplayName = fieldInjector.getDisplayName();
        assertNotNull("Display name for field injector must not be null", fieldDisplayName);
        // Expect the field name to appear in the display name
        assertTrue("Display name should contain the field name 'value'",
                fieldDisplayName.contains("value"));
        // Also expect the declaring class name to appear
        assertTrue("Display name should contain the declaring class name 'Sample'",
                fieldDisplayName.contains("Sample"));

        // ----- Test with a method injector -----
        Method method = Sample.class.getDeclaredMethod("doSomething");

        // Injector has a constructor that accepts a Method.
        Constructor<Injector> methodCtor = Injector.class.getDeclaredConstructor(Method.class);
        methodCtor.setAccessible(true);
        Injector methodInjector = methodCtor.newInstance(method);

        String methodDisplayName = methodInjector.getDisplayName();
        assertNotNull("Display name for method injector must not be null", methodDisplayName);
        // Expect the method name to appear in the display name
        assertTrue("Display name should contain the method name 'doSomething'",
                methodDisplayName.contains("doSomething"));
        // Also expect the declaring class name to appear
        assertTrue("Display name should contain the declaring class name 'Sample'",
                methodDisplayName.contains("Sample"));
    }
}
