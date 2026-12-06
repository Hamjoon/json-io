package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;

public class Resolver_isConvertable_14_STest {

    private enum TestEnum { ONE, TWO }

    @Test
    public void testIsConvertable() {
        Resolver resolver = new Resolver();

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
