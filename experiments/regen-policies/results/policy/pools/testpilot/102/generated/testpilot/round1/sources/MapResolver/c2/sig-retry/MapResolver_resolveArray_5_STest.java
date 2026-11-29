package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Tests for {@link MapResolver#resolveArray(java.lang.reflect.Type, java.util.List)}.
 */
public class MapResolver_resolveArray_5_STest {

    @Test
    public void testResolveArray() {
        // MapResolver now requires three arguments: ReadOptions, ReferenceTracker and Converter.
        MapResolver resolver = new MapResolver(new ReadOptions(),
                                               new ReferenceTracker(),
                                               new Converter());

        // ---- Test with a reference‑type array (String[]) ----
        List<Object> stringList = new ArrayList<>();
        stringList.add("alpha");
        stringList.add("beta");
        Object stringArrayObj = resolver.resolveArray(String[].class, stringList);
        assertTrue("Result should be a String[]", stringArrayObj instanceof String[]);
        String[] stringArray = (String[]) stringArrayObj;
        assertArrayEquals(new String[]{"alpha", "beta"}, stringArray);

        // ---- Test with a primitive array (int[]) ----
        List<Object> intList = new ArrayList<>();
        intList.add(10);
        intList.add(20);
        intList.add(30);
        Object intArrayObj = resolver.resolveArray(int[].class, intList);
        assertTrue("Result should be an int[]", intArrayObj instanceof int[]);
        int[] intArray = (int[]) intArrayObj;
        assertArrayEquals(new int[]{10, 20, 30}, intArray);
    }
}
