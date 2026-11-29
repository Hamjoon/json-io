package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class EmptyListFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyListFactory factory = new EmptyListFactory();
        JsonObject jsonObject = new JsonObject();               // empty placeholder, not used by the factory
        Resolver resolver = Mockito.mock(Resolver.class);      // resolver is not consulted for an empty list

        // Act
        Object result = factory.newInstance(List.class, jsonObject, resolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be a List", result instanceof List);
        assertTrue("Resulting list should be empty", ((List<?>) result).isEmpty());

        // The concrete implementation used by EmptyListFactory in json‑io is an ArrayList.
        // Verifying the concrete type makes the test robust against returning an immutable
        // Collections.emptyList() which would behave differently (e.g., throws on add).
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
    }
}
