package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.Collections;
import java.util.Enumeration;

import static org.junit.Assert.*;

public class EmptyEnumerationFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        EmptyEnumerationFactory factory = new EmptyEnumerationFactory();
        JsonObject dummyJson = new JsonObject();          // content is irrelevant for this factory
        Resolver dummyResolver = null;                    // resolver is not used

        // Act
        Object result = factory.newInstance(Enumeration.class, dummyJson, dummyResolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be an Enumeration", result instanceof Enumeration);
        @SuppressWarnings("unchecked")
        Enumeration<Object> enumeration = (Enumeration<Object>) result;

        // The enumeration must be empty – no elements should be present.
        assertFalse("Empty enumeration should have no elements", enumeration.hasMoreElements());

        // Additionally verify that the returned instance is the same as Collections.emptyEnumeration()
        // (the factory is expected to delegate to this standard implementation).
        assertSame("Factory should return Collections.emptyEnumeration()", 
                   Collections.emptyEnumeration(), enumeration);
    }
}
