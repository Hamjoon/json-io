package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class Injector_getName_5_SUTest {

    // Simple class used for reflection in the test
    public static class Dummy {
        public int myField;

        public void setMyField(int value) {
            this.myField = value;
        }
    }

    /**
     * Helper that creates an {@link Injector} for the supplied {@link Field} or {@link Method}
     * using whatever constructor the current version of {@code Injector} provides.
     *
     * @param member the reflective member (Field or Method)
     * @return a usable Injector instance
     * @throws Exception if no suitable constructor can be found or instantiated
     */
    private static Injector createInjector(Object member) throws Exception {
        // Look for a single‑argument constructor whose parameter type is assignable from the member's class
        for (Constructor<?> ctor : Injector.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 1 && params[0].isAssignableFrom(member.getClass())) {
                ctor.setAccessible(true);
                return (Injector) ctor.newInstance(member);
            }
        }
        // If we get here the current Injector implementation does not expose a suitable constructor.
        // As a fallback try the static factory methods that some versions provide.
        if (member instanceof Field) {
            try {
                return (Injector) Injector.class
                        .getDeclaredMethod("forField", Field.class)
                        .invoke(null, member);
            } catch (NoSuchMethodException ignored) {
            }
        } else if (member instanceof Method) {
            try {
                return (Injector) Injector.class
                        .getDeclaredMethod("forMethod", Method.class)
                        .invoke(null, member);
            } catch (NoSuchMethodException ignored) {
            }
        }
        throw new IllegalStateException("Unable to create Injector for member: " + member);
    }

    @Test
    public void testGetName() throws Exception {
        // ----- Test field based Injector -----
        Field field = Dummy.class.getDeclaredField("myField");
        Injector fieldInjector = createInjector(field);
        assertEquals("myField", fieldInjector.getName());

        // ----- Test method based Injector -----
        Method method = Dummy.class.getDeclaredMethod("setMyField", int.class);
        Injector methodInjector = createInjector(method);
        assertEquals("setMyField", methodInjector.getName());
    }
}
