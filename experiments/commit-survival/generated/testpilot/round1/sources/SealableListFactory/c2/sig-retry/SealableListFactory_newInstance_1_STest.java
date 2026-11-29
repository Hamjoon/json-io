package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link SealableListFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class SealableListFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        SealableListFactory factory = new SealableListFactory();

        JsonObject jObj = new JsonObject();
        jObj.put("dummy", "value"); // content is irrelevant for this test

        // Create a mock Resolver – no specific stubbing is required for this test.
        Resolver resolver = Mockito.mock(Resolver.class);

        // Act
        Object result = factory.newInstance(ArrayList.class, jObj, resolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be a List", result instanceof List);
        List<?> list = (List<?>) result;
        assertTrue("New list should be empty", list.isEmpty());
    }
}
