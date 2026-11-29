package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.util.io.Converter;   // <-- correct package for Converter
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class ArrayFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // ----- arrange -------------------------------------------------------
        // Items that the mocked JsonObject will return.  JsonObject.getItems()
        // is defined to return an Object[] so we provide an Object[] containing
        // the primitive values we want in the resulting int[].
        Object[] sourceItems = new Object[]{1, 2, 3};

        // mock JsonObject
        JsonObject json = Mockito.mock(JsonObject.class);
        Mockito.when(json.getItems()).thenReturn(sourceItems);
        // setTarget should simply return the argument it receives (the array)
        Mockito.when(json.setTarget(Mockito.any())).thenAnswer(inv -> inv.getArgument(0));

        // mock Converter – just echo the value it receives
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.convert(Mockito.any(), Mockito.eq(int.class)))
               .thenAnswer(inv -> inv.getArgument(0));

        // mock Resolver to return the mocked Converter
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.getConverter()).thenReturn(converter);

        // ArrayFactory for int[] (the array type we are testing)
        ArrayFactory factory = new ArrayFactory(int[].class);

        // ----- act -----------------------------------------------------------
        Object result = factory.newInstance(int[].class, json, resolver);

        // ----- assert --------------------------------------------------------
        assertTrue("Result should be an int[]", result instanceof int[]);
        int[] resultArray = (int[]) result;
        assertArrayEquals("Array contents must match the source items",
                new int[]{1, 2, 3}, resultArray);

        // verify that JsonObject.setTarget was called with the newly created array
        Mockito.verify(json).setTarget(resultArray);
    }
}
