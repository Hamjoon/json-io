package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import java.util.Collections;
import java.util.Enumeration;
import java.util.NoSuchElementException;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

public class EmptyEnumerationFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();
        JsonObject dummyJson = new JsonObject();               // content is irrelevant for an empty enum
        Resolver dummyResolver = mock(Resolver.class);        // resolver is not used

        // Act
        Object result = factory.newInstance(Enumeration.class, dummyJson, dummyResolver);

        // Assert – result must be a non‑null Enumeration with no elements
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an instance of Enumeration", result instanceof Enumeration);
        @SuppressWarnings("unchecked")
        Enumeration<Object> enumeration = (Enumeration<Object>) result;

        // The enumeration must be empty
        assertFalse("Empty enumeration should have no elements", enumeration.hasMoreElements());

        // nextElement() must throw NoSuchElementException
        try {
            enumeration.nextElement();
            fail("Calling nextElement() on an empty enumeration should throw NoSuchElementException");
        } catch (NoSuchElementException expected) {
            // expected path
        }

        // The factory should return the same singleton instance as Collections.emptyEnumeration()
        assertThat("Factory should return the standard empty enumeration instance",
                result, sameInstance(Collections.emptyEnumeration()));
    }
}
