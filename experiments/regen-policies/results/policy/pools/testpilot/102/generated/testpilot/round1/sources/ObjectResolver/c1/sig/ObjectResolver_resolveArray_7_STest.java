package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;

import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class ObjectResolver_resolveArray_7_STest {

    @Test
    public void testResolveArray() {
        // Arrange – create the resolver used for all sub‑tests
        ObjectResolver resolver = new ObjectResolver(new Injector());

        // ------------------------------------------------------------
        // 1️⃣ Resolve a reference‑type array (String[])
        // ------------------------------------------------------------
        Type stringArrayType = String[].class;
        List<Object> stringValues = Arrays.asList("alpha", "beta", "gamma");
        Object stringResult = resolver.resolveArray(stringArrayType, stringValues);

        assertTrue("Result should be a String[]", stringResult instanceof String[]);
        assertArrayEquals("String[] contents must match the source list",
                new String[]{"alpha", "beta", "gamma"},
                (String[]) stringResult);

        // ------------------------------------------------------------
        // 2️⃣ Resolve a primitive array (int[])
        // ------------------------------------------------------------
        Type intArrayType = int[].class;
        List<Object> intValues = Arrays.asList(10, 20, 30);
        Object intResult = resolver.resolveArray(intArrayType, intValues);

        assertTrue("Result should be an int[]", intResult instanceof int[]);
        assertArrayEquals("int[] contents must match the source list",
                new int[]{10, 20, 30},
                (int[]) intResult);

        // ------------------------------------------------------------
        // 3️⃣ Resolve when the suggested type is null – should fall back to Object[]
        // ------------------------------------------------------------
        Type nullType = null;
        List<Object> mixedValues = Arrays.asList(42, "answer", true);
        Object fallbackResult = resolver.resolveArray(nullType, mixedValues);

        assertTrue("Result should be an Object[] when type is null", fallbackResult instanceof Object[]);
        assertArrayEquals("Object[] contents must match the source list",
                new Object[]{42, "answer", true},
                (Object[]) fallbackResult);
    }
}
