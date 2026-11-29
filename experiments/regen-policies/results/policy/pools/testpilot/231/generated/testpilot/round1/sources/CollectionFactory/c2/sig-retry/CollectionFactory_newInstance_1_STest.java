package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.*;

public class CollectionFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        CollectionFactory factory = new CollectionFactory();
        JsonObject emptyJson = new JsonObject();               // no type information needed for these tests
        Resolver resolver = Mockito.mock(Resolver.class);     // resolver is not used by the factory for simple cases

        // 1. Interface types – should be mapped to sensible concrete implementations
        Object listInst = factory.newInstance(List.class, emptyJson, resolver);
        assertThat(listInst, Matchers.instanceOf(ArrayList.class));

        Object setInst = factory.newInstance(Set.class, emptyJson, resolver);
        assertThat(setInst, Matchers.instanceOf(HashSet.class));

        Object sortedSetInst = factory.newInstance(SortedSet.class, emptyJson, resolver);
        assertThat(sortedSetInst, Matchers.instanceOf(TreeSet.class));

        // Queue is mapped to ArrayDeque by CollectionFactory
        Object queueInst = factory.newInstance(Queue.class, emptyJson, resolver);
        assertThat(queueInst, Matchers.instanceOf(ArrayDeque.class));

        Object dequeInst = factory.newInstance(Deque.class, emptyJson, resolver);
        assertThat(dequeInst, Matchers.instanceOf(ArrayDeque.class));

        Object collectionInst = factory.newInstance(Collection.class, emptyJson, resolver);
        assertThat(collectionInst, Matchers.instanceOf(ArrayList.class));

        // 2. Concrete collection classes – should be instantiated directly
        Object arrayListInst = factory.newInstance(ArrayList.class, emptyJson, resolver);
        assertThat(arrayListInst, Matchers.instanceOf(ArrayList.class));

        Object linkedListInst = factory.newInstance(LinkedList.class, emptyJson, resolver);
        assertThat(linkedListInst, Matchers.instanceOf(LinkedList.class));

        Object hashSetInst = factory.newInstance(HashSet.class, emptyJson, resolver);
        assertThat(hashSetInst, Matchers.instanceOf(HashSet.class));

        // 3. Non‑collection class – should throw JsonIoException
        try {
            factory.newInstance(String.class, emptyJson, resolver);
            fail("Expected JsonIoException for non‑collection class");
        } catch (JsonIoException e) {
            // expected – verify that the message mentions the class name
            assertThat(e.getMessage(), Matchers.containsString("String"));
        }
    }
}
