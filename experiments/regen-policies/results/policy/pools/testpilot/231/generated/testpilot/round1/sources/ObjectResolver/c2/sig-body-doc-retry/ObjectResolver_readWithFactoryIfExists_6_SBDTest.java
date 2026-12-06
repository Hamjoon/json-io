package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import java.lang.reflect.Type;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests the protected {@code readWithFactoryIfExists} method of {@link ObjectResolver}.
 * The test verifies the early‑exit path when the inferred type is {@code null}
 * and the supplied object is not a {@link JsonObject}. In this situation the
 * method must return {@code null} without attempting any custom‑reader or
 * factory logic.
 */
public class ObjectResolver_readWithFactoryIfExists_6_SBDTest {

    @Test
    public void testReadWithFactoryIfExists() throws Exception {
        // Arrange – create the required constructor arguments as mocks.
        ReadOptions      mockReadOptions      = Mockito.mock(ReadOptions.class);
        ReferenceTracker mockReferenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter        mockConverter        = Mockito.mock(Converter.class);

        // Create a spy of ObjectResolver using the constructor that requires the three arguments.
        ObjectResolver resolver = Mockito.spy(new ObjectResolver(mockReadOptions, mockReferenceTracker, mockConverter));

        // Stub the helper methods that are called before the early‑exit logic (if any).
        Mockito.doReturn(mockReadOptions).when(resolver).getReadOptions();
        Mockito.doReturn(mockConverter).when(resolver).getConverter();

        // Act – invoke the protected method with a non‑JsonObject and a null inferred type.
        Object result = resolver.readWithFactoryIfExists("plain string", (Type) null);

        // Assert – the method should return null according to the early‑exit contract.
        assertThat("Result must be null when inferred type is null and object is not a JsonObject",
                result, is(nullValue()));
    }
}
