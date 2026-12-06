package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class MapResolver_resolveArray_5_SBTest {

    /**
     * Subclass that makes the protected {@code resolveArray} method public for testing.
     * The constructor supplies {@code null} arguments to the {@link MapResolver} super‑constructor
     * because the test only exercises {@code resolveArray}, which does not depend on those
     * collaborators.
     */
    private static class TestResolver extends MapResolver {
        public TestResolver() {
            super(null, null, null);
        }

        public Object callResolveArray(Type suggestedType, List<Object> list) {
            return resolveArray(suggestedType, list);
        }
    }

    @Test
    public void testResolveArray() {
        TestResolver resolver = new TestResolver();

        List<Object> source = Arrays.asList("alpha", "beta", "gamma");

        // 1️⃣ When the suggested type is null the method should return a plain Object[].
        Object resultNull = resolver.callResolveArray(null, source);
        assertTrue("Result should be an Object[] when suggested type is null", resultNull instanceof Object[]);
        assertArrayEquals("Array contents must match the source list", source.toArray(), (Object[]) resultNull);

        // 2️⃣ When the suggested type's raw class is Object.class the same behaviour is expected.
        Object resultObjectClass = resolver.callResolveArray(Object.class, source);
        assertTrue("Result should be an Object[] when raw type is Object.class", resultObjectClass instanceof Object[]);
        assertArrayEquals("Array contents must match the source list", source.toArray(), (Object[]) resultObjectClass);
    }
}
