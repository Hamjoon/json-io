package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factory.SealableSetFactory;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests the {@link SealableSetFactory#newInstance(Class, JsonObject, Resolver)} method.
 * The factory should create a new, empty mutable Set instance of the requested type.
 */
public class SealableSetFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        SealableSetFactory factory = new SealableSetFactory();
        Class<?> targetClass = HashSet.class;               // a concrete Set implementation
        JsonObject jsonObject = new JsonObject();           // not used by the factory for this case
        Resolver resolver = null;                           // not needed for simple Set creation

        // Act
        Object result = factory.newInstance(targetClass, jsonObject, resolver);

        // Assert
        assertNotNull("Factory should not return null", result);
        assertTrue("Result should be a Set", result instanceof Set);
        assertTrue("Result should be an instance of the requested class", targetClass.isInstance(result));

        @SuppressWarnings("unchecked")
        Set<Object> set = (Set<Object>) result;
        assertTrue("Newly created set should be empty", set.isEmpty());

        // Verify mutability – the set returned by the factory must allow modifications.
        Object dummyElement = new Object();
        assertTrue("Should be able to add an element to the set", set.add(dummyElement));
        assertEquals("Set size should be 1 after adding an element", 1, set.size());
        assertTrue("Set should contain the added element", set.contains(dummyElement));
    }
}
