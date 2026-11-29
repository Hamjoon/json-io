package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link MapResolver#traverseFields(com.cedarsoftware.io.JsonObject)}.
 *
 * The test creates a mock {@code JsonObject} that contains a single child field.
 * A spy of {@code MapResolver} is used so that the real {@code traverseFields}
 * implementation is exercised for the parent object while the recursive call for
 * the child is stubbed out (to avoid infinite recursion).  The verification
 * confirms that {@code traverseFields} is invoked exactly once for the child,
 * proving that the method correctly iterates over the fields of the supplied
 * {@code JsonObject}.
 */
public class MapResolver_traverseFields_2_STest {

    @Test
    public void testTraverseFields() {
        // ----- arrange -------------------------------------------------------
        // Mock the child JsonObject – it does not need any behaviour for this test.
        JsonObject childJson = Mockito.mock(JsonObject.class);

        // Mock the parent JsonObject to return a map containing the child.
        JsonObject parentJson = Mockito.mock(JsonObject.class);
        Map<String, JsonObject> fields = new HashMap<>();
        fields.put("child", childJson);
        Mockito.when(parentJson.getMap()).thenReturn(fields);
        // The type of the parent is irrelevant for this test, but we provide one
        // to avoid potential NPEs inside the implementation.
        Mockito.when(parentJson.getType()).thenReturn(java.util.HashMap.class);

        // Create mocks for the dependencies required by MapResolver's constructor.
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        // Create a spy of MapResolver so we can verify the recursive call.
        MapResolver resolver = Mockito.spy(new MapResolver(readOptions, referenceTracker, converter));

        // Stub the recursive call for the child to do nothing – this prevents
        // an endless recursion when the real method is executed.
        Mockito.doNothing().when(resolver).traverseFields(childJson);

        // ----- act -----------------------------------------------------------
        resolver.traverseFields(parentJson);

        // ----- assert ---------------------------------------------------------
        // Verify that the resolver attempted to traverse the child field exactly once.
        Mockito.verify(resolver, Mockito.times(1)).traverseFields(childJson);
        // Also verify that the parent’s fields were accessed.
        Mockito.verify(parentJson, Mockito.times(1)).getMap();
    }
}
