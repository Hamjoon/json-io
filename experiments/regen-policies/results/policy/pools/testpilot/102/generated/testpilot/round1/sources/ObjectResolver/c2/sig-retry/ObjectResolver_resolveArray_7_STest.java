package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ObjectResolver_resolveArray_7_STest {

    @Test
    public void testResolveArray() {
        // The ObjectResolver constructor requires three arguments.
        // For the purpose of this test they are not used, so we can safely pass nulls.
        ObjectResolver resolver = new ObjectResolver(null, null, null);

        // ---- Test with a reference‑type array (String[]) ----
        List<Object> stringList = new ArrayList<>();
        stringList.add("alpha");
        stringList.add("beta");
        stringList.add("gamma");

        Type stringArrayType = String[].class;
        Object stringResult = resolver.resolveArray(stringArrayType, stringList);

        assertTrue("Result should be a String[]", stringResult instanceof String[]);
        String[] stringArray = (String[]) stringResult;
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, stringArray);

        // ---- Test with a primitive‑type array (int[]) ----
        List<Object> intList = new ArrayList<>();
        intList.add(10);
        intList.add(20);
        intList.add(30);

        Type intArrayType = int[].class;
        Object intResult = resolver.resolveArray(intArrayType, intList);

        assertTrue("Result should be an int[]", intResult instanceof int[]);
        int[] intArray = (int[]) intResult;
        assertArrayEquals(new int[]{10, 20, 30}, intArray);
    }
}
