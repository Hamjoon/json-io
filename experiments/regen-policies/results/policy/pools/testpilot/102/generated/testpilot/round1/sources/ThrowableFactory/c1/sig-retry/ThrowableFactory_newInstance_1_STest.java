package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Objects;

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

        // Create a simple Resolver that returns the expected cause when asked for the nested cause JsonObject
        Exception expectedCause = new Exception("inner cause");
        Resolver resolver = new Resolver() {
            @Override
            public Object resolve(JsonObject json) {
                // The resolver is only expected to be called for the cause JsonObject in this test.
                // Return the pre‑created expectedCause when the exact JsonObject instance is supplied.
                return Objects.equals(json, causeJson) ? expectedCause : null;
            }
        };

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
