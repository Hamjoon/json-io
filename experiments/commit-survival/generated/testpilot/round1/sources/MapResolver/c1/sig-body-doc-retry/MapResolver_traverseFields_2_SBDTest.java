package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class MapResolver_traverseFields_2_SBDTest {

    @Test
    public void testTraverseFields() {
        // ----- arrange ---------------------------------------------------------

        // a JsonObject that will be used as the referenced target
        JsonObject referenced = new JsonObject();
        referenced.put("value", "the‑real‑object");

        // a JsonObject that contains a @ref id pointing to the above object
        JsonObject childWithRef = new JsonObject();
        childWithRef.setReferenceId(99L);               // @ref id

        // the main JsonObject that we will pass to traverseFields()
        JsonObject root = new JsonObject();
        root.put("myField", childWithRef);
        root.setTarget(new Object());                  // non‑null target to verify it gets cleared

        // ----- mocks -----------------------------------------------------------

        // mock the collaborators required by MapResolver's constructor
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);
        Converter converter = Mockito.mock(Converter.class);

        // create a spy of MapResolver so we can stub its protected helpers
        MapResolver resolver = Mockito.spy(new MapResolver(readOptions, referenceTracker, converter));

        // stub read‑options – we do not need any injector map for this test
        Mockito.when(readOptions.getDeepInjectorMap(Mockito.any(Class.class))).thenReturn(null);

        // stub the reference tracker – the resolver will look up id 99L here
        Mockito.when(referenceTracker.getReference(99L)).thenReturn(referenced);

        // push() is used for nested objects; for this test we can make it a no‑op
        Mockito.doNothing().when(resolver).push(Mockito.any(JsonObject.class));

        // ----- act -------------------------------------------------------------

        resolver.traverseFields(root);

        // ----- assert ----------------------------------------------------------

        // the field should now point to the referenced JsonObject
        assertSame("Field should be replaced with the referenced JsonObject",
                referenced, root.get("myField"));

        // after traversal the target must be cleared
        assertNull("Target should be cleared after traversal", root.getTarget());
    }
}
