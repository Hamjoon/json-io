package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * Test that {@link Resolver#getReadOptions()} returns the same {@code ReadOptions}
 * instance that the underlying {@link JsonReader} holds.
 *
 * The original test failed because:
 * <ul>
 *   <li>{@code JsonReader.ReadOptions} is not a public type, so it cannot be imported directly.</li>
 *   <li>{@code JsonReader} does not have a public constructor that accepts a JSON string.</li>
 *   <li>{@code Resolver} is abstract and therefore cannot be instantiated directly.</li>
 * </ul>
 *
 * This fixed version uses reflection to create the required {@code ReadOptions}
 * instance and to invoke the non‑public {@code getReadOptions()} method on
 * {@code JsonReader}.  An anonymous concrete subclass of {@code Resolver} is
 * provided to allow instantiation.
 */
public class Resolver_getReadOptions_1_STest {

    @Test
    public void testGetReadOptions() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a JsonReader instance using its package‑private ReadOptions.
        // --------------------------------------------------------------------
        // Obtain the (package‑private) ReadOptions class via reflection.
        Class<?> readOptionsClass = Class.forName("com.cedarsoftware.io.JsonReader$ReadOptions");

        // Instantiate ReadOptions using its no‑arg constructor.
        Constructor<?> roCtor = readOptionsClass.getDeclaredConstructor();
        roCtor.setAccessible(true);
        Object readOptionsInstance = roCtor.newInstance();

        // Construct the JsonReader with the ReadOptions instance.
        Constructor<JsonReader> jsonReaderCtor = JsonReader.class.getDeclaredConstructor(readOptionsClass);
        jsonReaderCtor.setAccessible(true);
        JsonReader jsonReader = jsonReaderCtor.newInstance(readOptionsInstance);

        // --------------------------------------------------------------------
        // 2. Retrieve the ReadOptions from JsonReader via reflection.
        // --------------------------------------------------------------------
        Method getReadOptionsMethod = JsonReader.class.getDeclaredMethod("getReadOptions");
        getReadOptionsMethod.setAccessible(true);
        Object expectedOptions = getReadOptionsMethod.invoke(jsonReader);
        assertNotNull("JsonReader should provide a non‑null ReadOptions instance", expectedOptions);

        // --------------------------------------------------------------------
        // 3. Create a concrete Resolver (Resolver is abstract) using an
        //    anonymous subclass that implements the single abstract method.
        // --------------------------------------------------------------------
        Resolver resolver = new Resolver(jsonReader) {
            @Override
            public Class resolveClass(String className) {
                try {
                    return Class.forName(className);
                } catch (ClassNotFoundException e) {
                    return null;
                }
            }
        };

        // --------------------------------------------------------------------
        // 4. Verify that Resolver#getReadOptions returns the same instance.
        // --------------------------------------------------------------------
        Object actualOptions = resolver.getReadOptions();
        assertNotNull("Resolver#getReadOptions should not return null", actualOptions);
        assertSame("Resolver#getReadOptions should return the same instance as JsonReader#getReadOptions",
                expectedOptions, actualOptions);
    }
}
