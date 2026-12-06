package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Tests the protected {@code readWithFactoryIfExists(Object, Class<?>)} method of {@link ObjectResolver}.
 * The test uses a concrete subclass that exposes the protected method as public.
 */
public class ObjectResolver_readWithFactoryIfExists_6_SDTest {

    /**
     * Simple class that provides a static factory method matching the convention used by
     * {@code ObjectResolver.readWithFactoryIfExists}.  The method name and signature are chosen
     * based on the implementation of json‑io (a static method named {@code jsonReader} that takes
     * the raw JSON value and the target type, and returns an instance of the target type).
     */
    public static class FactoryClass {
        public final String payload;

        public FactoryClass(String payload) {
            this.payload = payload;
        }

        /** Factory method that {@link ObjectResolver} should discover and invoke. */
        public static FactoryClass jsonReader(Object o, Class<?> inferredType) {
            // The actual content of {@code o} is irrelevant for this test – we just return a known value.
            return new FactoryClass("created‑by‑factory");
        }
    }

    /**
     * Subclass of {@link ObjectResolver} that makes the protected method visible for testing.
     * The superclass does not have a no‑arg constructor, so we provide the required arguments.
     */
    private static class TestableObjectResolver extends ObjectResolver {
        TestableObjectResolver() {
            // The three arguments are required by ObjectResolver's constructor.
            // Using the default constructors of the required types is sufficient for this test.
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        public Object invokeReadWithFactoryIfExists(Object o, Class<?> inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }
    }

    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        TestableObjectResolver resolver = new TestableObjectResolver();

        // -----------------------------------------------------------------
        // 1. No custom factory present – the method must return null.
        // -----------------------------------------------------------------
        Object noFactoryResult = resolver.invokeReadWithFactoryIfExists("some‑json‑value", Integer.class);
        assertNull("When no factory exists the result must be null", noFactoryResult);

        // -----------------------------------------------------------------
        // 2. Custom factory present – the method must invoke it and return its value.
        // -----------------------------------------------------------------
        Object withFactoryResult = resolver.invokeReadWithFactoryIfExists("ignored‑json‑value", FactoryClass.class);
        assertNotNull("Factory should have been invoked and a non‑null object returned", withFactoryResult);
        assertTrue("Returned object must be an instance of FactoryClass", withFactoryResult instanceof FactoryClass);

        FactoryClass fc = (FactoryClass) withFactoryResult;
        assertEquals("FactoryClass instance must contain the value set by the factory method",
                     "created‑by‑factory", fc.payload);

        // -----------------------------------------------------------------
        // 3. Verify that the factory method was indeed the one we defined.
        // -----------------------------------------------------------------
        Method factoryMethod = FactoryClass.class.getDeclaredMethod("jsonReader", Object.class, Class.class);
        assertNotNull("Factory method should exist", factoryMethod);
        assertTrue("Factory method must be static", java.lang.reflect.Modifier.isStatic(factoryMethod.getModifiers()));
    }
}
