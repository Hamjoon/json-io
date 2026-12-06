package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_isConvertable_14_STest {

    private enum TestEnum { ONE, TWO }

    /**
     * Provide a minimal concrete implementation of the abstract {@link Resolver}
     * so that the test can instantiate it. The implementation simply returns the
     * supplied object unchanged for both resolve methods – the behaviour of
     * {@code isConvertable} (the method under test) does not depend on the
     * resolve logic.
     */
    private static final Resolver RESOLVER = new Resolver() {
        @Override
        public Object resolve(Object o, String path) {
            return o;
        }

        @Override
        public Object resolve(Object o) {
            return o;
        }
    };

    @Test
    public void testIsConvertable() {
        Resolver resolver = RESOLVER;

        // Types that are expected to be convertable
        assertTrue("int primitive should be convertable", resolver.isConvertable(int.class));
        assertTrue("Integer wrapper should be convertable", resolver.isConvertable(Integer.class));
        assertTrue("boolean primitive should be convertable", resolver.isConvertable(boolean.class));
        assertTrue("Boolean wrapper should be convertable", resolver.isConvertable(Boolean.class));
        assertTrue("String should be convertable", resolver.isConvertable(String.class));
        assertTrue("Enum should be convertable", resolver.isConvertable(TestEnum.class));

        // Types that are NOT expected to be convertable
        assertFalse("Object class should NOT be convertable", resolver.isConvertable(Object.class));
        assertFalse("Custom test class should NOT be convertable", resolver.isConvertable(Resolver_isConvertable_14_STest.class));
        assertFalse("Array type should NOT be convertable", resolver.isConvertable(int[].class));
    }
}
