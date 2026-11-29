package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class SealableListFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – create a JsonObject that represents a list with three integer elements
        JsonObject json = new JsonObject();
        json.put("$type", "java.util.ArrayList");               // type hint used by the factory
        json.put("$values", Arrays.asList(10, 20, 30));        // the actual list contents

        // A resolver that simply returns the supplied object (no special reference handling needed)
        Resolver resolver = Mockito.mock(Resolver.class);
        Mockito.when(resolver.resolve(Mockito.any()))
               .thenAnswer(invocation -> invocation.getArgument(0));

        SealableListFactory factory = new SealableListFactory();

        // Act – invoke the method under test
        Object result = factory.newInstance(List.class, json, resolver);

        // Assert – the result should be a List containing the same elements in order
        assertNotNull("Factory returned null", result);
        assertTrue("Result should be a List", result instanceof List);

        @SuppressWarnings("unchecked")
        List<Object> list = (List<Object>) result;

        // The list must be a new instance, not the same object that was stored in the JsonObject
        assertNotSame("Factory should create a new List instance", json.get("$values"), list);

        // Verify size and content
        assertEquals("List size mismatch", 3, list.size());
        assertEquals("First element mismatch", 10, list.get(0));
        assertEquals("Second element mismatch", 20, list.get(1));
        assertEquals("Third element mismatch", 30, list.get(2));
    }
}
