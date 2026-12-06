package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import java.util.List;
import java.util.ArrayList;
import static org.junit.Assert.*;

import static org.mockito.Mockito.*;

public class EmptyListFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyListFactory factory = new EmptyListFactory();
        JsonObject jsonObject = mock(JsonObject.class);
        Resolver resolver = mock(Resolver.class);
        Class<?> targetClass = ArrayList.class;

        // Act
        Object result = factory.newInstance(targetClass, jsonObject, resolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be a List", result instanceof List);
        assertTrue("Resulting list should be empty", ((List<?>) result).isEmpty());

        // The factory returns an immutable empty list (Collections.emptyList()),
        // which may not be the exact class requested. Verify that the returned
        // list is indeed the standard empty list implementation.
        assertEquals("Result should be the standard empty list implementation",
                java.util.Collections.emptyList().getClass(), result.getClass());
    }
}
