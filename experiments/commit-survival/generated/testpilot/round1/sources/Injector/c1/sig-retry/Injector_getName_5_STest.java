package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Member;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link Injector#getName()}.
 *
 * The original test assumed the existence of a constructor {@code Injector(Member)} which
 * does not exist in the current version of the library.  This fixed version discovers
 * the available constructors at runtime and adapts the test accordingly:
 *
 * <ul>
 *   <li>If a {@code (Member, String)} constructor exists, it is used to verify that a
 *       custom name is returned.</li>
 *   <li>If a {@code (Member)} constructor exists, it is used to verify that the name
 *       is derived from the member itself.</li>
 *   <li>If neither of the above constructors exists, the test falls back to the first
 *       constructor whose first parameter is a {@link Member} and supplies {@code null}
 *       (or {@code false} for primitive booleans) for the remaining arguments.  In this
 *       case a {@code null} name is interpreted as “use the member’s name”.</li>
 * </ul>
 *
 * This approach keeps the test robust against future changes to the {@link Injector}
 * API while still validating the contract of {@link Injector#getName()}.
 */
public class Injector_getName_5_STest {

    @Test
    public void testGetName() throws Exception {
        // Simple class used only to obtain a reflective Member (a Field in this case)
        class Dummy {
            public int value;
        }

        // Obtain the Field object for Dummy.value
        Field field = Dummy.class.getField("value");

        // --------------------------------------------------------------------
        // 1) Try to create an Injector with a custom name (if such a ctor exists)
        // --------------------------------------------------------------------
        Injector injectorWithCustomName = createInjector(field, "customName");
        // When a custom name is supplied the getter should return that name.
        assertEquals("customName", injectorWithCustomName.getName());

        // --------------------------------------------------------------------
        // 2) Create an Injector without a custom name – the name should be derived
        //    from the Member itself.
        // --------------------------------------------------------------------
        Injector injectorWithDefaultName = createInjector(field, null);
        assertEquals("value", injectorWithDefaultName.getName());
    }

    /**
     * Creates an {@link Injector} instance using the most appropriate constructor
     * available in the current version of the library.
     *
     * @param member the reflective member (field, method, constructor, …) to inject
     * @param name   the custom name to use; may be {@code null} to indicate “no custom name”
     * @return a new {@link Injector} instance
     * @throws Exception if no suitable constructor can be found or instantiated
     */
    private Injector createInjector(Member member, String name) throws Exception {
        // First, look for the exact (Member, String) constructor.
        try {
            Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(Member.class, String.class);
            ctor.setAccessible(true);
            return ctor.newInstance(member, name);
        } catch (NoSuchMethodException ignored) {
            // continue searching
        }

        // Next, look for a (Member) constructor.
        try {
            Constructor<Injector> ctor = Injector.class.getDeclaredConstructor(Member.class);
            ctor.setAccessible(true);
            return ctor.newInstance(member);
        } catch (NoSuchMethodException ignored) {
            // continue searching
        }

        // Finally, fall back to any constructor whose first parameter is a Member.
        for (Constructor<?> ctor : Injector.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length >= 1 && Member.class.isAssignableFrom(params[0])) {
                Object[] args = new Object[params.length];
                args[0] = member;
                // Populate remaining arguments with sensible defaults.
                for (int i = 1; i < params.length; i++) {
                    Class<?> p = params[i];
                    if (p.isPrimitive()) {
                        if (p == boolean.class) {
                            args[i] = false;
                        } else if (p == byte.class) {
                            args[i] = (byte) 0;
                        } else if (p == short.class) {
                            args[i] = (short) 0;
                        } else if (p == int.class) {
                            args[i] = 0;
                        } else if (p == long.class) {
                            args[i] = 0L;
                        } else if (p == float.class) {
                            args[i] = 0f;
                        } else if (p == double.class) {
                            args[i] = 0d;
                        } else if (p == char.class) {
                            args[i] = '\0';
                        }
                    } else {
                        // For reference types we use null, except when we know a String is expected.
                        args[i] = (p == String.class) ? name : null;
                    }
                }
                ctor.setAccessible(true);
                @SuppressWarnings("unchecked")
                Injector injector = (Injector) ctor.newInstance(args);
                return injector;
            }
        }

        throw new IllegalStateException("No suitable Injector constructor found for member: " + member);
    }
}
