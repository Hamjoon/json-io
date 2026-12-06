package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.factory.ArrayFactory;
import org.junit.Test;

import java.util.Arrays;
import java.lang.reflect.Array;

import static org.junit.Assert.*;

public class ArrayFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // ----- test primitive int[] creation -----
        JsonObject intJson = new JsonObject();
        intJson.put("length", 3);
        intJson.put("value", Arrays.asList(7, 14, 21));

        ArrayFactory factory = new ArrayFactory();
        Object intArrayObj = factory.newInstance(int[].class, intJson, null);

        // verify type and contents
        assertTrue("Result should be an int[]", intArrayObj instanceof int[]);
        assertEquals("Array length should be 3", 3, Array.getLength(intArrayObj));
        assertEquals("First element should be 7", 7, Array.get(intArrayObj, 0));
        assertEquals("Second element should be 14", 14, Array.get(intArrayObj, 1));
        assertEquals("Third element should be 21", 21, Array.get(intArrayObj, 2));

        // ----- test object String[] creation -----
        JsonObject strJson = new JsonObject();
        strJson.put("length", 2);
        strJson.put("value", Arrays.asList("alpha", "beta"));

        Object strArrayObj = factory.newInstance(String[].class, strJson, null);

        // verify type and contents
        assertTrue("Result should be a String[]", strArrayObj instanceof String[]);
        assertEquals("Array length should be 2", 2, Array.getLength(strArrayObj));
        assertEquals("First element should be \"alpha\"", "alpha", ((String[]) strArrayObj)[0]);
        assertEquals("Second element should be \"beta\"", "beta", ((String[]) strArrayObj)[1]);
    }
}
