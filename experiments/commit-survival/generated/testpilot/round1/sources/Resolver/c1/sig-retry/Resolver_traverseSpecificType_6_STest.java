package com.cedarsoftware.io;

import com.cedarsoftware.io.Resolver;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.JsonObject;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;

/**
 * Tests for {@link Resolver#traverseSpecificType(JsonObject)}.
 */
public class Resolver_traverseSpecificType_6_STest {

    @Test
    public void testTraverseSpecificType() {
        // ----- Arrange -------------------------------------------------------
        // Mock a JsonObject that will return a type hint when asked.
        JsonObject jsonObj = Mockito.mock(JsonObject.class);
        Mockito.when(jsonObj.getType()).thenReturn("java.util.ArrayList");

        // Mock a JsonReader – the resolver only needs it for construction.
        JsonReader mockReader = Mockito.mock(JsonReader.class);

        // Create a concrete Resolver instance.  Resolver is abstract in this
        // version of the library, so we provide no‑op implementations for the
        // abstract methods that are not exercised by this test.
        Resolver resolver = new Resolver(mockReader) {
            @Override
            protected Object resolveReference(JsonObject jsonObject) {
                return null; // not used in this test
            }

            @Override
            protected Object resolveObject(JsonObject jsonObject) {
                return null; // not used in this test
            }
        };

        // ----- Act -----------------------------------------------------------
        resolver.traverseSpecificType(jsonObj);

        // ----- Assert --------------------------------------------------------
        // Verify that the resolver called setTargetClass with the correct Class.
        Mockito.verify(jsonObj).setTargetClass(ArrayList.class);
    }
}
