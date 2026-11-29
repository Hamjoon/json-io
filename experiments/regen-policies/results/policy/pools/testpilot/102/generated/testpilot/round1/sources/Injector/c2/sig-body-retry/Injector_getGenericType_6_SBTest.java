package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.*;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Injector_getGenericType_6_SBTest {

    /** Simple class containing a generic field that we can reflect on. */
    private static class Sample {
        List<String> strings;   // generic field
    }

    /**
     * Helper that creates an {@link Injector} for the supplied {@link Field}.
     * Json‑io’s {@code Injector} does not have a public constructor that takes only a {@code Field};
     * instead it provides a static factory method {@code forField(Field, Object)} (or a two‑arg
     * constructor {@code Injector(Field, Object)}).  This method tries the factory first and,
     * if it does not exist, falls back to the constructor.
     */
    private static Injector createInjector(Field field) throws Exception {
        // 1️⃣ Try static factory method: Injector.forField(Field, Object)
        for (Method m : Injector.class.getDeclaredMethods()) {
            if (Modifier.isStatic(m.getModifiers())
                && m.getName().equals("forField")
                && m.getParameterCount() == 2
                && m.getParameterTypes()[0] == Field.class) {
                m.setAccessible(true);
                Object result = m.invoke(null, field, null);
                if (result instanceof Injector) {
                    return (Injector) result;
                }
            }
        }

        // 2️⃣ Try any constructor whose first parameter is a Field
        for (Constructor<?> ctor : Injector.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length >= 1 && params[0] == Field.class) {
                ctor.setAccessible(true);
                // Build argument list: first argument is the field, remaining are nulls
                Object[] args = new Object[params.length];
                args[0] = field;
                for (int i = 1; i < args.length; i++) {
                    args[i] = null; // safe for any reference type
                }
                Object instance = ctor.newInstance(args);
                if (instance instanceof Injector) {
                    return (Injector) instance;
                }
            }
        }

        // 3️⃣ As a last resort, use Unsafe to allocate an instance (very unlikely to be needed)
        try {
            Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
            unsafeField.setAccessible(true);
            Unsafe unsafe = (Unsafe) unsafeField.get(null);
            Injector injector = (Injector) unsafe.allocateInstance(Injector.class);
            // Manually set the internal field that holds the reflected Field, if such a field exists.
            // This is defensive – most environments will have succeeded earlier.
            for (Field f : Injector.class.getDeclaredFields()) {
                if (f.getType() == Field.class) {
                    f.setAccessible(true);
                    f.set(injector, field);
                    break;
                }
            }
            return injector;
        } catch (Throwable ignored) {
            // ignore – will fall through to error
        }

        throw new IllegalStateException("Could not create Injector for field " + field);
    }

    @Test
    public void testGetGenericType() throws Exception {
        // Obtain the Field object for the generic field.
        Field field = Sample.class.getDeclaredField("strings");

        // Create an Injector that wraps the field.
        Injector injector = createInjector(field);
        assertNotNull("Unable to instantiate Injector for the given Field", injector);

        // Invoke the method under test.
        Type genericType = injector.getGenericType();

        // Verify that the returned type is a ParameterizedType representing List<String>.
        assertTrue("Returned type should be a ParameterizedType", genericType instanceof ParameterizedType);
        ParameterizedType pType = (ParameterizedType) genericType;

        // Raw type must be java.util.List
        assertEquals(List.class, pType.getRawType());

        // There must be exactly one actual type argument and it must be java.lang.String
        Type[] args = pType.getActualTypeArguments();
        assertThat("List should have exactly one type argument", args, arrayWithSize(1));
        assertEquals(String.class, args[0]);
    }
}
