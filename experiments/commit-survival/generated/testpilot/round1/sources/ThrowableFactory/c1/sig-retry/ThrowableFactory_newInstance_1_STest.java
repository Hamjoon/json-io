package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ThrowableFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – create the factory under test
        ThrowableFactory factory = new ThrowableFactory();

        // Create a JsonObject that represents the Throwable to be built
        JsonObject causeJson = new JsonObject();
        causeJson.put("message", "inner cause");

        JsonObject throwableJson = new JsonObject();
        throwableJson.put("message", "top level message");
        throwableJson.put("cause", causeJson);   // nested cause object

        // Mock a Resolver that will be asked to resolve the nested cause JsonObject.
        // The Resolver interface in json‑io defines resolve(JsonObject, Class<?>).
        Resolver resolver = Mockito.mock(Resolver.class);
        IllegalStateException expectedCause = new IllegalStateException("inner cause");
        Mockito.when(resolver.resolve(causeJson, Throwable.class)).thenReturn(expectedCause);

        // Act – invoke the factory
        Object result = factory.newInstance(IllegalArgumentException.class, throwableJson, resolver);

        // Assert – the result is a correctly populated IllegalArgumentException
        assertThat(result, instanceOf(IllegalArgumentException.class));
        IllegalArgumentException ex = (IllegalArgumentException) result;

        // Message should be taken from the JsonObject
        assertEquals("top level message", ex.getMessage());

        // Cause should be the object returned by the resolver
        assertSame(expectedCause, ex.getCause());

        // Verify that the resolver was called exactly once with the cause JsonObject
        Mockito.verify(resolver, Mockito.times(1)).resolve(causeJson, Throwable.class);
    }
}
