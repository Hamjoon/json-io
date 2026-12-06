package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Fixed test for {@link ObjectResolver#readWithFactoryIfExists(Object, Class)}.
 * <p>
 * The original test failed because {@code ObjectResolver} does not have a no‑arg
 * constructor – it requires {@code ReadOptions}, {@code ReferenceTracker} and
 * {@code Converter}.  The test now supplies those dependencies via a concrete
 * subclass that forwards a suitable constructor to the superclass.
 */
public class ObjectResolver_readWithFactoryIfExists_6_STest {

    /**
     * Simple class that provides a static factory method named {@code valueOf}.
     * The {@code readWithFactoryIfExists} method should detect this method and use it
     * to create an instance when the inferred type is {@code MyClass}.
     */
    public static class MyClass {
        private final String value;

        private MyClass(String value) {
            this.value = value;
        }

        public static MyClass valueOf(String s) {
            return new MyClass(s);
        }

        public String getValue() {
            return value;
        }
    }

    /**
     * Class without any static factory method. The resolver should simply return the
     * original object unchanged when this type is supplied.
     */
    public static class NoFactory {
        // no factory methods
    }

    /**
     * Subclass of {@link ObjectResolver} that exposes the protected
     * {@code readWithFactoryIfExists} method for testing.
     * <p>
     * The superclass constructor requires three arguments; we provide simple
     * default instances (or {@code null} where a concrete implementation is not
     * needed for the purpose of this test).
     */
    public static class TestResolver extends ObjectResolver {
        public TestResolver() {
            super(new ReadOptions(), new ReferenceTracker(), new Converter());
        }

        public Object callReadWithFactoryIfExists(Object o, Class<?> inferredType) {
            return super.readWithFactoryIfExists(o, inferredType);
        }
    }

    @Test
    public void testReadWithFactoryIfExists() {
        TestResolver resolver = new TestResolver();

        // ---- Case 1: target class has a static factory method ----
        Object factoryResult = resolver.callReadWithFactoryIfExists("factoryInput", MyClass.class);
        assertTrue("Result should be an instance of MyClass", factoryResult instanceof MyClass);
        assertEquals("factoryInput", ((MyClass) factoryResult).getValue());

        // ---- Case 2: target class has no factory method ----
        String original = "plainString";
        Object noFactoryResult = resolver.callReadWithFactoryIfExists(original, NoFactory.class);
        // When no factory is found the resolver must return the original object unchanged.
        assertSame("When no factory exists the original object should be returned", original, noFactoryResult);
    }
}
