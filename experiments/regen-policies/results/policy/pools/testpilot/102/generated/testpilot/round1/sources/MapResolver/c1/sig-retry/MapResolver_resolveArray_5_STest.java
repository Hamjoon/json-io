package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Fixed test for {@link MapResolver#resolveArray(Class, List)}.
 * <p>
 * The original test failed because {@link MapResolver} no longer has a no‑arg
 * constructor.  The current constructor requires a {@link ReadOptions},
 * {@link ReferenceTracker}, and a {@link Converter}.  This version supplies
 * those dependencies using their public no‑arg constructors, which are the
 * standard way to obtain default instances in the library.
 */
public class MapResolver_resolveArray_5_STest {

    @Test
    public void testResolveArray() {
        // Create a MapResolver with the required constructor arguments.
        MapResolver resolver = new MapResolver(
                new ReadOptions(),
                new ReferenceTracker(),
                new Converter()
        );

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
