package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class MapResolver_resolveArray_5_SBTest {

    /**
     * Subclass that makes the protected {@code resolveArray} method visible for testing.
     */
    private static class TestMapResolver extends MapResolver {
        public Object resolveArrayPublic(Type suggestedType, List<Object> list) {
            return super.resolveArray(suggestedType, list);
        }
    }

    @Test
    public void testResolveArray() {
        TestMapResolver resolver = new TestMapResolver();

        List<Object> list = Arrays.asList("alpha", 42, true);

        // ---- Case 1: suggestedType == null ----
        Object resultNull = resolver.resolveArrayPublic(null, list);
        assertTrue("Result should be an array when suggestedType is null", resultNull instanceof Object[]);
        Object[] arrayNull = (Object[]) resultNull;
        assertEquals("Array length should match input list size", list.size(), arrayNull.length);
        assertArrayEquals("Array contents should match the original list", list.toArray(), arrayNull);

        // ---- Case 2: suggestedType == Object.class ----
        Object resultObject = resolver.resolveArrayPublic(Object.class, list);
        assertTrue("Result should be an array when suggestedType is Object.class", resultObject instanceof Object[]);
        Object[] arrayObject = (Object[]) resultObject;
        assertEquals("Array length should match input list size", list.size(), arrayObject.length);
        assertArrayEquals("Array contents should match the original list", list.toArray(), arrayObject);
    }
}
