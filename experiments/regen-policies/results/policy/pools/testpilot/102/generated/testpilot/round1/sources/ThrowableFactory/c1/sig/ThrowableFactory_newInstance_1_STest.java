package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests the {@link ThrowableFactory#newInstance(Class, JsonObject, Resolver)} method.
 */
public class ThrowableFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange – create a JsonObject that represents a Throwable with a message and a cause
        JsonObject causeJson = new JsonObject();
        causeJson.put("class", "java.lang.Exception");
        causeJson.put("message", "inner cause");

        JsonObject throwableJson = new JsonObject();
        throwableJson.put("class", "java.lang.RuntimeException");
        throwableJson.put("message", "outer message");
        throwableJson.put("cause", causeJson);

        // Mock a Resolver that will be asked to resolve the nested cause JsonObject
        Resolver resolver = Mockito.mock(Resolver.class);
        Exception expectedCause = new Exception("inner cause");
        Mockito.when(resolver.resolve(causeJson)).thenReturn(expectedCause);

        // Act – invoke the factory
        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(RuntimeException.class, throwableJson, resolver);

        // Assert – the result should be a RuntimeException with the correct message and cause
        assertThat(result, instanceOf(RuntimeException.class));
        RuntimeException runtimeException = (RuntimeException) result;
        assertThat(runtimeException.getMessage(), is("outer message"));
        assertThat(runtimeException.getCause(), sameInstance(expectedCause));
    }
}
