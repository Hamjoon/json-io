package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.ArrayFactory;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ArrayFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange ------------------------------------------------------------
        // Target array type: Integer[]
        Class<?> arrayClass = Integer[].class;

        // Build a JsonObject that mimics the JSON representation of an array
        List<Object> rawValues = new ArrayList<>();
        rawValues.add(10);
        rawValues.add(20);
        rawValues.add(30);

        JsonObject json = new JsonObject();
        json.put("value", rawValues);   // the key used by ArrayFactory for the element list

        // Mock a Resolver that simply returns the supplied object (identity resolver)
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.resolve(Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        // Act ----------------------------------------------------------------
        ArrayFactory factory = new ArrayFactory();
        Object result = factory.newInstance(arrayClass, json, resolver);

        // Assert -------------------------------------------------------------
        // The result must be an Integer[] of the correct length
        assertThat(result, instanceOf(Integer[].class));
        Integer[] array = (Integer[]) result;
        assertThat(array.length, is(3));

        // Verify that each element was passed through the resolver
        for (Object raw : rawValues) {
            Mockito.verify(resolver).resolve(raw);
        }

        // Verify the content of the created array matches the original values
        assertArrayEquals(new Integer[]{10, 20, 30}, array);
    }
}
