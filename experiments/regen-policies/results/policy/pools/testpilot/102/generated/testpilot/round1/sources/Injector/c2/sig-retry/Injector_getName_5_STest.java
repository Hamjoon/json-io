package com.cedarsoftware.io.reflect;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link Injector#getName()}.
 *
 * The original test assumed that {@code Injector} had a private field named {@code name},
 * which is not guaranteed by the implementation.  This version adapts to the actual
 * class structure:
 *
 * <ul>
 *   <li>It first looks for a constructor that accepts a {@code String} argument
 *       (the name). If found, it uses that constructor to set the name.</li>
 *   <li>If no such constructor exists, it falls back to a no‑arg constructor and,
 *       if a {@code name} field is present, sets it via reflection.</li>
 *   <li>Finally it asserts that {@code getName()} returns the expected value.</li>
 * </ul>
 */
public class Injector_getName_5_STest {

    @Test
    public void testGetName() throws Exception {
        final String expectedName = "myInjectorName";

        Injector injector = null;

        // --------------------------------------------------------------------
        // 1. Try to find a constructor that takes a String (the name) as a parameter.
        // --------------------------------------------------------------------
        Constructor<?>[] ctors = Injector.class.getDeclaredConstructors();
        Constructor<?> nameCtor = null;
        int nameParamIndex = -1;

        for (Constructor<?> ctor : ctors) {
            Class<?>[] params = ctor.getParameterTypes();
            for (int i = 0; i < params.length; i++) {
                if (params[i] == String.class) {
                    nameCtor = ctor;
                    nameParamIndex = i;
                    break;
                }
            }
            if (nameCtor != null) {
                break;
            }
        }

        if (nameCtor != null) {
            // ----------------------------------------------------------------
            // 2. Use the constructor that accepts a name.
            // ----------------------------------------------------------------
            nameCtor.setAccessible(true);
            Object[] args = new Object[nameCtor.getParameterCount()];
            args[nameParamIndex] = expectedName; // set the name argument
            injector = (Injector) nameCtor.newInstance(args);
        } else {
            // ----------------------------------------------------------------
            // 3. No suitable constructor – fall back to a no‑arg constructor.
            // ----------------------------------------------------------------
            try {
                Constructor<Injector> noArgCtor = Injector.class.getDeclaredConstructor();
                noArgCtor.setAccessible(true);
                injector = noArgCtor.newInstance();
            } catch (NoSuchMethodException e) {
                // As a last resort, use the first available constructor with all nulls.
                assertTrue("Injector must have at least one constructor", ctors.length > 0);
                Constructor<?> firstCtor = ctors[0];
                firstCtor.setAccessible(true);
                Object[] args = new Object[firstCtor.getParameterCount()]; // all nulls
                injector = (Injector) firstCtor.newInstance(args);
            }

            // ----------------------------------------------------------------
            // 4. If a private field named "name" exists, set it directly.
            // ----------------------------------------------------------------
            Field nameField = null;
            Class<?> search = Injector.class;
            while (search != null) {
                try {
                    nameField = search.getDeclaredField("name");
                    break;
                } catch (NoSuchFieldException ignored) {
                    search = search.getSuperclass();
                }
            }
            if (nameField != null) {
                nameField.setAccessible(true);
                nameField.set(injector, expectedName);
            }
        }

        // --------------------------------------------------------------------
        // 5. Verify that getName() returns the expected value.
        // --------------------------------------------------------------------
        assertEquals("Injector.getName() should return the name supplied at construction",
                     expectedName, injector.getName());
    }
}
