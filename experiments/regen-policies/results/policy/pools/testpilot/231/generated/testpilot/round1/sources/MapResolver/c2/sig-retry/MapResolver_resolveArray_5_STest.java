package com.cedarsoftware.io;

import org.junit.Test;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class MapResolver_resolveArray_5_STest {

    @Test
    public void testResolveArray() throws Exception {
        // Arrange – create a MapResolver with the constructor it expects.
        // The three arguments are not used by the private resolveArray method,
        // so passing nulls is sufficient for the purpose of this test.
        MapResolver resolver = new MapResolver(null, null, null);

        Method resolveArray = MapResolver.class.getDeclaredMethod(
                "resolveArray", Type.class, List.class);
        resolveArray.setAccessible(true);

        // Act & Assert – primitive int[] conversion
        List<Object> intList = Arrays.asList(1, 2, 3);
        Object intResult = resolveArray.invoke(resolver, int[].class, intList);
        assertTrue("Result should be an int[]", intResult instanceof int[]);
        assertArrayEquals(new int[]{1, 2, 3}, (int[]) intResult);

        // Act & Assert – object String[] conversion
        List<Object> strList = Arrays.asList("a", "b", "c");
        Object strResult = resolveArray.invoke(resolver, String[].class, strList);
        assertTrue("Result should be a String[]", strResult instanceof String[]);
        assertArrayEquals(new String[]{"a", "b", "c"}, (String[]) strResult);
    }
}
