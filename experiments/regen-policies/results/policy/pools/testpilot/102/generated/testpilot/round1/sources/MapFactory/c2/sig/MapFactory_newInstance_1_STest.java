package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.AbstractMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.SortedMap;
import java.util.TreeMap;

/**
 * Tests for {@link MapFactory#newInstance(Class, JsonObject, Resolver)}.
 */
public class MapFactory_newInstance_1_STest {

    @Test
    public void testNewInstance() {
        // Arrange
        MapFactory factory = new MapFactory();
        JsonObject mockJson = Mockito.mock(JsonObject.class);
        Resolver mockResolver = Mockito.mock(Resolver.class);

        // Act & Assert – interface Map should give a HashMap
        Object mapObj1 = factory.newInstance(Map.class, mockJson, mockResolver);
        assertThat(mapObj1, Matchers.instanceOf(HashMap.class));
        assertTrue(((Map<?, ?>) mapObj1).isEmpty());

        // Act & Assert – interface SortedMap should give a TreeMap
        Object mapObj2 = factory.newInstance(SortedMap.class, mockJson, mockResolver);
        assertThat(mapObj2, Matchers.instanceOf(TreeMap.class));
        assertTrue(((Map<?, ?>) mapObj2).isEmpty());

        // Act & Assert – concrete LinkedHashMap should be instantiated as‑is
        Object mapObj3 = factory.newInstance(LinkedHashMap.class, mockJson, mockResolver);
        assertThat(mapObj3, Matchers.instanceOf(LinkedHashMap.class));
        assertTrue(((Map<?, ?>) mapObj3).isEmpty());

        // Act & Assert – attempting to instantiate an abstract Map implementation should fail
        try {
            factory.newInstance(AbstractMap.class, mockJson, mockResolver);
            fail("Expected JsonIoException when trying to instantiate an abstract class");
        } catch (JsonIoException expected) {
            // expected exception
            assertThat(expected.getMessage(), Matchers.containsString("cannot instantiate"));
        }
    }
}
