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

public class CollectionFactory_newInstance_1_SBTest {

    @Test
    public void testNewInstance() {
        // Arrange
        CollectionFactory factory = new CollectionFactory();
        JsonObject dummyJson = new JsonObject(); // content is irrelevant for this factory
        Resolver resolver = Mockito.mock(Resolver.class);

        // Mapping of interface to the concrete class we expect
        Map<Class<?>, Class<?>> expectations = new LinkedHashMap<>();
        expectations.put(Deque.class, ArrayDeque.class);
        expectations.put(Queue.class, LinkedList.class);
        expectations.put(List.class, ArrayList.class);
        expectations.put(NavigableSet.class, TreeSet.class);
        expectations.put(SortedSet.class, TreeSet.class);
        expectations.put(Set.class, LinkedHashSet.class);
        expectations.put(Collection.class, ArrayList.class);

        // Act & Assert for each supported collection type
        for (Map.Entry<Class<?>, Class<?>> entry : expectations.entrySet()) {
            Class<?> iface = entry.getKey();
            Class<?> expectedImpl = entry.getValue();

            Object result = factory.newInstance(iface, dummyJson, resolver);
            assertNotNull("Factory returned null for " + iface.getName(), result);
            assertThat("Factory returned wrong type for " + iface.getName(),
                    result, Matchers.instanceOf(expectedImpl));
        }

        // Verify that an unsupported class triggers JsonIoException
        try {
            factory.newInstance(String.class, dummyJson, resolver);
            fail("Expected JsonIoException for unsupported class");
        } catch (JsonIoException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("CollectionFactory handed Class for which it was not expecting"));
        }
    }
}
