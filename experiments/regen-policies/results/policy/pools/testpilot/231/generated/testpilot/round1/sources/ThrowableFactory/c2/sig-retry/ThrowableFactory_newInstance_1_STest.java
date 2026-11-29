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
        // Arrange – create a JsonObject that represents a Throwable with a message and a cause
        JsonObject causeJson = new JsonObject();
        causeJson.put("message", "inner cause");

        JsonObject throwableJson = new JsonObject();
        throwableJson.put("message", "outer message");
        throwableJson.put("cause", causeJson);

        // The cause we expect the resolver to return
        NullPointerException expectedCause = new NullPointerException("inner cause");

        // Mock a Resolver that will resolve the cause JsonObject to the expected Throwable
        Resolver resolver = Mockito.mock(Resolver.class);
        // The Resolver API uses a generic method; using any(Class.class) avoids the
        // compile‑time problem that arose when specifying Class<Throwable>.
        Mockito.when(resolver.resolveObject(Mockito.eq(causeJson), Mockito.any(Class.class)))
               .thenReturn(expectedCause);

        // Act – invoke the factory
        ThrowableFactory factory = new ThrowableFactory();
        Object result = factory.newInstance(IllegalArgumentException.class, throwableJson, resolver);

        // Assert – the result is an IllegalArgumentException with the correct message and cause
        assertThat(result, instanceOf(IllegalArgumentException.class));
        IllegalArgumentException ex = (IllegalArgumentException) result;
        assertThat(ex.getMessage(), is("outer message"));
        assertThat(ex.getCause(), sameInstance(expectedCause));
    }
}
