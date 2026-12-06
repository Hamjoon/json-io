package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertSame;

/**
 * Tests the {@code WriteOptionsBuilder#addIncludedFields(Map<Class<?>, Collection<String>>)} method.
 */
public class WriteOptionsBuilder_addIncludedFields_37_SBDTest {

    @Test
    public void testAddIncludedFields() {
        // Arrange – create a real builder and spy on it so we can verify internal delegation
        WriteOptionsBuilder realBuilder = new WriteOptionsBuilder();
        WriteOptionsBuilder builder = Mockito.spy(realBuilder);

        // Stub the overloaded addIncludedFields(Class, Collection) to simply return the builder.
        // This prevents any side‑effects while still allowing verification of the call.
        Mockito.doReturn(builder)
               .when(builder)
               .addIncludedFields(Mockito.any(Class.class), Mockito.anyCollection());

        // Prepare a map with two distinct classes and field collections
        Map<Class<?>, Collection<String>> included = new HashMap<>();
        included.put(String.class, Arrays.asList("value", "hash"));
        included.put(Integer.class, Arrays.asList("value"));

        // Act – invoke the method under test
        WriteOptionsBuilder result = builder.addIncludedFields(included);

        // Assert – the method should return the same builder instance (fluent API)
        assertSame("Method should return the same builder instance", builder, result);

        // Verify that the map‑based method itself was invoked once
        Mockito.verify(builder, Mockito.times(1)).addIncludedFields(included);

        // Verify that the overloaded method was called once for each map entry with the exact arguments
        Mockito.verify(builder, Mockito.times(1))
               .addIncludedFields(String.class, included.get(String.class));
        Mockito.verify(builder, Mockito.times(1))
               .addIncludedFields(Integer.class, included.get(Integer.class));

        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(builder);
    }
}
