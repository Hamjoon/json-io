package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ObjectResolver_readWithFactoryIfExists_6_STest {

    // Simple class with a static factory method that the resolver can invoke.
    public static class TestFactoryClass {
        public static TestFactoryClass create() {
            return new TestFactoryClass();
        }
    }

    // Sub‑class that makes the protected method visible for testing.
    private static class TestableObjectResolver extends ObjectResolver {
        public TestableObjectResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        public Object invokeReadWithFactoryIfExists(Object o, Type inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }
    }

    @Test
    public void testReadWithFactoryIfExists() {
        // ---------- case 1: a map that contains a factory definition ----------
        Map<String, Object> mapWithFactory = new HashMap<>();
        // The factory string must be the fully‑qualified class name + "." + method name.
        String factoryString = TestFactoryClass.class.getName() + ".create";
        mapWithFactory.put("@factory", factoryString);

        TestableObjectResolver resolver = new TestableObjectResolver();

        // The resolver should recognise the factory and invoke it, returning a new instance.
        Object created = resolver.invokeReadWithFactoryIfExists(mapWithFactory, TestFactoryClass.class);
        assertNotNull("Factory should have produced an object", created);
        assertTrue("Result should be an instance of TestFactoryClass", created instanceof TestFactoryClass);
        // The returned object must not be the original map.
        assertNotSame("Result must not be the original map", mapWithFactory, created);

        // ---------- case 2: an object without a factory definition ----------
        String plainObject = "plain string";
        Object untouched = resolver.invokeReadWithFactoryIfExists(plainObject, String.class);
        // When no factory is present the original object should be returned unchanged.
        assertSame("Object without factory should be returned unchanged", plainObject, untouched);
    }
}
