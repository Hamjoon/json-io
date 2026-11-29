package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.List;
import org.mockito.Mockito;

public class EmptyListFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange: create the factory and mock dependencies (they are not used by the method)
        EmptyListFactory factory = new EmptyListFactory();
        JsonObject mockJsonObject = Mockito.mock(JsonObject.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act: invoke the method under test
        Object result = factory.newInstance(List.class, mockJsonObject, mockResolver);

        // Assert: the result should be the canonical empty list instance
        assertSame("Factory should return Collections.emptyList()", Collections.emptyList(), result);
        assertTrue("Result should be an instance of List", result instanceof List);
        // Use a raw List to avoid generic capture issues when testing mutability
        @SuppressWarnings("unchecked")
        List<Object> list = (List<Object>) result;
        assertEquals("List should be empty", 0, list.size());

        // Verify immutability: attempts to modify the list must throw UnsupportedOperationException
        try {
            list.add("test");
            fail("Adding to the empty list should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        try {
            list.remove(0);
            fail("Removing from the empty list should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }
    }
}
