package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Tests for {@link CollectionFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class CollectionFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        CollectionFactory factory = new CollectionFactory();
        JsonObject dummy = new JsonObject();               // no special data needed for these tests
        Resolver resolver = Mockito.mock(Resolver.class); // resolver is not used by the current implementation

        // Act & Assert – concrete collection class
        Object listInstance = factory.newInstance(ArrayList.class, dummy, resolver);
        assertTrue("Expected an ArrayList instance", listInstance instanceof ArrayList);
        assertTrue("Instance should also be assignable to List", listInstance instanceof List);

        // Act & Assert – collection interface (Set)
        Object setInstance = factory.newInstance(Set.class, dummy, resolver);
        // The factory chooses LinkedHashSet for the Set interface (current implementation detail)
        assertTrue("Expected a LinkedHashSet instance for Set interface", setInstance instanceof LinkedHashSet);
        assertTrue("Instance should also be assignable to Set", setInstance instanceof Set);

        // Act & Assert – non‑collection type should raise JsonIoException
        try {
            factory.newInstance(String.class, dummy, resolver);
            fail("Expected JsonIoException when creating a non‑collection type");
        } catch (JsonIoException e) {
            // Expected path – verify the message mentions the unsupported type
            assertTrue(e.getMessage().contains("String"));
        }
    }
}
