package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;

public class CollectionFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        CollectionFactory factory = new CollectionFactory();
        JsonObject jObj = new JsonObject();               // empty JsonObject – not used by the factory
        Resolver resolver = Mockito.mock(Resolver.class); // resolver is not consulted for simple collections

        // Act & Assert

        // 1. Concrete collection class – should return a fresh instance of the same class
        Object arrayList = factory.newInstance(ArrayList.class, jObj, resolver);
        assertTrue("Expected instance of ArrayList", arrayList instanceof ArrayList);

        // 2. Interface List – factory should fall back to a concrete implementation (ArrayList)
        Object list = factory.newInstance(List.class, jObj, resolver);
        assertTrue("Expected instance of List to be an ArrayList", list instanceof ArrayList);

        // 3. Interface Set – factory should fall back to a concrete implementation (LinkedHashSet)
        Object set = factory.newInstance(Set.class, jObj, resolver);
        assertTrue("Expected instance of Set", set instanceof Set);
        // The concrete type is implementation‑specific; we only require it to be a Set and not a SortedSet
        assertFalse("Set instance should not be a SortedSet", set instanceof SortedSet);

        // 4. Interface SortedSet – factory should return a TreeSet
        Object sortedSet = factory.newInstance(SortedSet.class, jObj, resolver);
        assertTrue("Expected instance of SortedSet", sortedSet instanceof SortedSet);
        assertTrue("Expected SortedSet implementation to be TreeSet", sortedSet instanceof TreeSet);

        // 5. Interface Queue – factory should fall back to a concrete implementation (LinkedList)
        Object queue = factory.newInstance(Queue.class, jObj, resolver);
        assertTrue("Expected instance of Queue", queue instanceof Queue);
        // The concrete type is implementation‑specific; LinkedList is the typical fallback
        assertTrue("Expected Queue implementation to be LinkedList", queue instanceof LinkedList);
    }
}
