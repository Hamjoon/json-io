package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

public class MapResolver_resolveArray_5_STest {

    @Test
    public void testResolveArray() {
        MapResolver resolver = new MapResolver();

        // ----- Test resolving an Object array (String[]) -----
        List<Object> stringList = Arrays.asList("alpha", "beta", "gamma");
        Object stringArrayObj = resolver.resolveArray(String[].class, stringList);
        assertTrue("Result should be a String[]", stringArrayObj instanceof String[]);
        String[] stringArray = (String[]) stringArrayObj;
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, stringArray);

        // ----- Test resolving a primitive int array (int[]) -----
        List<Object> intList = Arrays.asList(10, 20, 30);
        Object intArrayObj = resolver.resolveArray(int[].class, intList);
        assertTrue("Result should be an int[]", intArrayObj instanceof int[]);
        int[] intArray = (int[]) intArrayObj;
        assertArrayEquals(new int[]{10, 20, 30}, intArray);
    }
}
