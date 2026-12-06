package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.lang.reflect.Type;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Resolver#toJavaObjects(JsonObject, Type)}.
 */
public class Resolver_toJavaObjects_4_SBDTest {

    @Test
    public void testToJavaObjectsReturnsNullWhenRootObjectIsNull() {
        // Arrange: create a real (or mock) Resolver that will invoke the actual method.
        // Using CALLS_REAL_METHODS makes the mock delegate to the real implementation
        // for any non‑stubbed method (i.e., toJavaObjects), while allowing us to avoid
        // dealing with the internal abstract/complex parts of Resolver.
        Resolver resolver = Mockito.mock(Resolver.class, Mockito.CALLS_REAL_METHODS);

        // Act: invoke the method with a null JsonObject.
        Type anyType = String.class;               // the type argument is irrelevant when rootObj is null
        Object result = resolver.toJavaObjects(null, anyType);

        // Assert: the method should return null for a null root object.
        assertThat("Result should be null when the root JsonObject is null", result, is(nullValue()));
    }
}
