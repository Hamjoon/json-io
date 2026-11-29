package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.factories.CollectionFactory;
import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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
        JsonObject emptyJson = new JsonObject(); // no special data needed for these tests
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // 1. Concrete collection class – should be instantiated directly.
        Object arrayListInstance = factory.newInstance(ArrayList.class, emptyJson, mockResolver);
        assertThat("Concrete ArrayList should be instantiated", arrayListInstance, Matchers.instanceOf(ArrayList.class));

        // 2. Interface List – should default to ArrayList.
        Object listInstance = factory.newInstance(List.class, emptyJson, mockResolver);
        assertThat("List interface should resolve to an ArrayList", listInstance, Matchers.instanceOf(ArrayList.class));

        // 3. Interface Set – should default to LinkedHashSet.
        Object setInstance = factory.newInstance(Set.class, emptyJson, mockResolver);
        assertThat("Set interface should resolve to a LinkedHashSet", setInstance, Matchers.instanceOf(LinkedHashSet.class));

        // 4. Non‑collection type – should throw JsonIoException.
        try {
            factory.newInstance(String.class, emptyJson, mockResolver);
            fail("Expected JsonIoException when creating a non‑collection type");
        } catch (JsonIoException e) {
            // Expected path – verify the message mentions collection incompatibility.
            assertTrue("Exception message should mention collection", e.getMessage().toLowerCase().contains("collection"));
        }
    }
}
