package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link SealableListFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class SealableListFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        SealableListFactory factory = new SealableListFactory();

        JsonObject jObj = new JsonObject();
        jObj.put("dummy", "value"); // content is irrelevant for this test

        @SuppressWarnings("unchecked")
        Resolver resolver = Mockito.mock(Resolver.class);
        // The resolver is not expected to supply an object for this factory, but we verify that it is invoked.
        Mockito.when(resolver.resolve(any(JsonObject.class), eq(ArrayList.class))).thenReturn(null);

        // Act
        Object result = factory.newInstance(ArrayList.class, jObj, resolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be a List", result instanceof List);
        List<?> list = (List<?>) result;
        assertTrue("New list should be empty", list.isEmpty());

        // Verify that the resolver was consulted (even if it returned null)
        Mockito.verify(resolver, Mockito.atLeastOnce())
                .resolve(eq(jObj), eq(ArrayList.class));
    }
}
