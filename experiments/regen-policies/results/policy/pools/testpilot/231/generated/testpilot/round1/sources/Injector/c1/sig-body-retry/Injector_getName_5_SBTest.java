package com.cedarsoftware.io.reflect;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

/**
 * Fixed test for {@link Injector#getName()}.
 *
 * The original test attempted to use a non‑existent constructor
 * {@code Injector(Field)} which caused a {@code NoSuchMethodException}.
 * This version creates an {@code Injector} instance using the available
 * no‑arg constructor (or any single‑argument constructor that can accept a
 * {@code Field}) and then injects the target {@code Field} via reflection.
 * The test then verifies that {@code getName()} returns the expected field
 * name.
 */
public class Injector_getName_5_SBTest {

    @Test
    public void testGetName() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Dummy class with a known field name
        class Dummy {
            public int sampleField;
        }

        // Obtain the Field instance for the known field
        Field targetField = Dummy.class.getDeclaredField("sampleField");

        // ----- Act -----------------------------------------------------------
        // Try to locate a constructor that can accept a Field directly.
        // If none exists, fall back to the no‑arg constructor and set the
        // internal field reflectively.
        Injector injector = createInjectorWithField(targetField);

        // Retrieve the name reported by the Injector
        String name = injector.getName();

        // ----- Assert ---------------------------------------------------------
        assertEquals("sampleField", name);
    }

    /**
     * Creates an {@link Injector} instance that wraps the supplied {@code Field}.
     *
     * The method first searches for a constructor whose single parameter type
     * is assignable from {@code Field}. If such a constructor is found it is
     * used. Otherwise the no‑arg constructor is used and the private field that
     * stores the wrapped {@code Field} is set via reflection. The private field
     * name is guessed as {@code "field"} or {@code "member"} – both are tried.
     *
     * @param field the field to be wrapped by the Injector
     * @return an Injector instance that will return {@code field.getName()}
     *         from {@code getName()}
     * @throws Exception if reflection fails
     */
    private Injector createInjectorWithField(Field field) throws Exception {
        // 1. Look for a constructor that can accept the Field directly
        for (Constructor<?> ctor : Injector.class.getDeclaredConstructors()) {
            Class<?>[] params = ctor.getParameterTypes();
            if (params.length == 1 && params[0].isAssignableFrom(Field.class)) {
                ctor.setAccessible(true);
                return (Injector) ctor.newInstance(field);
            }
        }

        // 2. No suitable constructor – use the no‑arg constructor
        Constructor<Injector> noArgCtor = Injector.class.getDeclaredConstructor();
        noArgCtor.setAccessible(true);
        Injector injector = noArgCtor.newInstance();

        // 3. Inject the Field into the private member of Injector.
        //    The internal field is typically named "field" or "member".
        //    Try both names.
        String[] possibleNames = {"field", "member", "targetField", "injectable"};
        IllegalAccessException accessProblem = null;
        for (String name : possibleNames) {
            try {
                java.lang.reflect.Field internal = Injector.class.getDeclaredField(name);
                internal.setAccessible(true);
                internal.set(injector, field);
                return injector; // success
            } catch (NoSuchFieldException e) {
                // try next possible name
            } catch (IllegalAccessException e) {
                accessProblem = e; // remember for later
            }
        }

        // If we reach here, we couldn't locate the internal field.
        // Re‑throw a clear exception.
        if (accessProblem != null) {
            throw accessProblem;
        }
        throw new NoSuchFieldException(
                "Unable to locate a suitable field inside Injector to hold the target Field. " +
                "Tried names: field, member, targetField, injectable.");
    }
}
