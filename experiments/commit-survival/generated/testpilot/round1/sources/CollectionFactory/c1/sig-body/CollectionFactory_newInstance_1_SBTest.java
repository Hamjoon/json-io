package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.*;

public class CollectionFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        CollectionFactory factory = new CollectionFactory();

        // The method does not use JsonObject or Resolver, so we can pass null.
        JsonObject dummyJson = null;
        Resolver dummyResolver = null;

        // Deque -> ArrayDeque
        Object deque = factory.newInstance(Deque.class, dummyJson, dummyResolver);
        assertThat(deque, Matchers.instanceOf(ArrayDeque.class));

        // Queue -> LinkedList
        Object queue = factory.newInstance(Queue.class, dummyJson, dummyResolver);
        assertThat(queue, Matchers.instanceOf(LinkedList.class));

        // List -> ArrayList
        Object list = factory.newInstance(List.class, dummyJson, dummyResolver);
        assertThat(list, Matchers.instanceOf(ArrayList.class));

        // NavigableSet -> TreeSet
        Object navigableSet = factory.newInstance(NavigableSet.class, dummyJson, dummyResolver);
        assertThat(navigableSet, Matchers.instanceOf(TreeSet.class));

        // SortedSet -> TreeSet
        Object sortedSet = factory.newInstance(SortedSet.class, dummyJson, dummyResolver);
        assertThat(sortedSet, Matchers.instanceOf(TreeSet.class));

        // Set -> LinkedHashSet
        Object set = factory.newInstance(Set.class, dummyJson, dummyResolver);
        assertThat(set, Matchers.instanceOf(LinkedHashSet.class));

        // Collection (generic) -> ArrayList
        Object collection = factory.newInstance(Collection.class, dummyJson, dummyResolver);
        assertThat(collection, Matchers.instanceOf(ArrayList.class));

        // Unsupported class should throw JsonIoException
        try {
            factory.newInstance(String.class, dummyJson, dummyResolver);
            fail("Expected JsonIoException for unsupported class");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("CollectionFactory handed Class for which it was not expecting"));
        }
    }
}
