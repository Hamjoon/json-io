package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.HashSet;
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
        JsonObject jsonObject = new JsonObject();               // empty – no special data needed for collection creation
        Resolver resolver = Mockito.mock(Resolver.class);      // resolver is not used by the factory for plain collections

        // Act & Assert – concrete collection classes
        Object arrayList = factory.newInstance(ArrayList.class, jsonObject, resolver);
        assertThat(arrayList, instanceOf(ArrayList.class));
        assertTrue(((ArrayList<?>) arrayList).isEmpty());

        Object hashSet = factory.newInstance(HashSet.class, jsonObject, resolver);
        assertThat(hashSet, instanceOf(HashSet.class));
        assertTrue(((HashSet<?>) hashSet).isEmpty());

        Object linkedHashSet = factory.newInstance(LinkedHashSet.class, jsonObject, resolver);
        assertThat(linkedHashSet, instanceOf(LinkedHashSet.class));
        assertTrue(((LinkedHashSet<?>) linkedHashSet).isEmpty());

        // Act & Assert – interface types should result in a concrete implementation
        Object list = factory.newInstance(List.class, jsonObject, resolver);
        // json‑io chooses ArrayList for List interface
        assertThat(list, instanceOf(ArrayList.class));

        Object set = factory.newInstance(Set.class, jsonObject, resolver);
        // json‑io chooses HashSet for Set interface
        assertThat(set, instanceOf(HashSet.class));

        // Act & Assert – unsupported type should throw JsonIoException
        try {
            factory.newInstance(String.class, jsonObject, resolver);
            fail("Expected JsonIoException for unsupported collection type");
        } catch (JsonIoException e) {
            // The actual message from CollectionFactory for an unsupported type
            assertThat(e.getMessage(), containsString("CollectionFactory handed Class"));
        }
    }
}
