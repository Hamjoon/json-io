package com.cedarsoftware.io;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests for the protected {@code ObjectResolver#resolveArray(Type, List<Object>)} method.
 * The test class resides in the same package, allowing direct access to the protected method.
 */
public class ObjectResolver_resolveArray_7_STest {

    @Test
    public void testResolveArray() {
        // Construct an ObjectResolver with the default collaborators required by its constructor.
        ReadOptions readOptions = new ReadOptions();          // default read options
        ReferenceTracker referenceTracker = new ReferenceTracker(); // tracks object references during read
        Converter converter = new Converter();                // handles type conversion

        ObjectResolver resolver = new ObjectResolver(readOptions, referenceTracker, converter);

        // ----- Test primitive int[] conversion -----
        List<Object> intValues = new ArrayList<>();
        intValues.add(10);
        intValues.add(20);
        intValues.add(30);

        Object intArrayObj = resolver.resolveArray(int[].class, intValues);
        assertTrue("Result should be an int[]", intArrayObj instanceof int[]);
        int[] intArray = (int[]) intArrayObj;
        assertArrayEquals("Primitive int[] values should match the list", new int[]{10, 20, 30}, intArray);

        // ----- Test object String[] conversion -----
        List<Object> stringValues = new ArrayList<>();
        stringValues.add("alpha");
        stringValues.add("beta");
        stringValues.add("gamma");

        Object stringArrayObj = resolver.resolveArray(String[].class, stringValues);
        assertTrue("Result should be a String[]", stringArrayObj instanceof String[]);
        String[] stringArray = (String[]) stringArrayObj;
        assertArrayEquals("String[] values should match the list", new String[]{"alpha", "beta", "gamma"}, stringArray);
    }
}
