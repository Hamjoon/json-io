package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Enumeration;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.Assert.*;

public class EmptyEnumerationFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act
        Object result = factory.newInstance(List.class, mockJson, mockResolver);

        // Assert: result is a non‑null Enumeration
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of Enumeration",
                result instanceof Enumeration<?>);

        // Assert: the Enumeration is empty
        @SuppressWarnings("unchecked")
        Enumeration<Object> enumeration = (Enumeration<Object>) result;
        assertFalse("Empty enumeration should have no elements", enumeration.hasMoreElements());

        // Assert: calling nextElement throws NoSuchElementException
        try {
            enumeration.nextElement();
            fail("Calling nextElement() on an empty enumeration should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected behavior
        }

        // Verify that the method does not interact with the supplied JsonObject or Resolver
        Mockito.verifyNoInteractions(mockJson, mockResolver);
    }
}
