package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class EmptyListFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyListFactory factory = new EmptyListFactory();
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act
        Object result = factory.newInstance(List.class, mockJson, mockResolver);

        // Assert: result is a List, empty, immutable and the canonical empty list instance
        assertThat("Result should be a List", result, instanceOf(List.class));
        List<?> list = (List<?>) result;

        assertTrue("List should be empty", list.isEmpty());
        assertSame("Should return the singleton empty list from Collections", Collections.emptyList(), list);

        // Verify immutability – adding an element must throw UnsupportedOperationException
        // Use a raw List reference to bypass generic capture restrictions
        @SuppressWarnings("unchecked")
        List rawList = (List) list;
        try {
            rawList.add("test");
            fail("Adding to the empty list should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Verify that the factory does not interact with the JsonObject or Resolver
        Mockito.verifyNoInteractions(mockJson, mockResolver);
    }
}
