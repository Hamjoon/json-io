package com.cedarsoftware.io;

import com.cedarsoftware.io.ObjectResolver;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.ReferenceTracker;
import com.cedarsoftware.io.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

public class ObjectResolver_resolveArray_7_STest {

    @Test
    public void testResolveArray() {
        // Construct ObjectResolver with the required collaborators.
        ObjectResolver resolver = new ObjectResolver(new ReadOptions(),
                                                     new ReferenceTracker(),
                                                     new Converter());

        // 1. Resolve a String[] array
        List<Object> stringList = Arrays.asList("alpha", "beta", "gamma");
        String[] stringArray = (String[]) resolver.resolveArray(String[].class, stringList);
        assertArrayEquals(new String[]{"alpha", "beta", "gamma"}, stringArray);

        // 2. Resolve a primitive int[] array
        List<Object> intList = Arrays.asList(1, 2, 3, 4);
        int[] intArray = (int[]) resolver.resolveArray(int[].class, intList);
        assertArrayEquals(new int[]{1, 2, 3, 4}, intArray);

        // 3. Resolve an Object[] array with mixed element types
        List<Object> mixedList = Arrays.asList("text", 42, true);
        Object[] mixedArray = (Object[]) resolver.resolveArray(Object[].class, mixedList);
        assertEquals(3, mixedArray.length);
        assertEquals("text", mixedArray[0]);
        assertEquals(42, mixedArray[1]);
        assertEquals(true, mixedArray[2]);
    }
}
