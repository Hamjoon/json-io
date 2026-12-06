package com.cedarsoftware.io;

import com.cedarsoftware.io.MapResolver;
import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import java.util.Map;

/**
 * Tests the {@code MapResolver#traverseFields(JsonObject)} method.
 * The test focuses on the reference‑resolution branch:
 * when a field value is a {@code JsonObject} that carries a {@code @ref}
 * (i.e. {@code getReferenceId()} returns a non‑null id), the resolver
 * must replace the field value with the actual referenced {@code JsonObject}
 * obtained from the {@code ReferenceTracker}.
 */
public class MapResolver_traverseFields_2_SBDTest {

    @Test
    public void testTraverseFields() {
        // ----- Arrange ---------------------------------------------------------

        // 1. Create the JsonObject that will be passed to traverseFields().
        JsonObject root = new JsonObject();
        // The field "refField" will contain a JsonObject that represents a @ref.
        JsonObject refPlaceholder = Mockito.mock(JsonObject.class);
        // Simulate a reference id of 42L.
        Mockito.when(refPlaceholder.getReferenceId()).thenReturn(42L);
        // The placeholder does not have a target (it is just a reference holder).
        Mockito.when(refPlaceholder.getTarget()).thenReturn(null);
        // Put the placeholder into the root map.
        root.put("refField", refPlaceholder);

        // 2. Prepare the object that the reference id should resolve to.
        JsonObject actualTarget = new JsonObject();
        actualTarget.put("realKey", "realValue");
        // The target object is considered the real instance that the @ref points to.
        // In a real scenario its target would be the deserialized POJO; for this test
        // we only need the JsonObject itself.
        actualTarget.setTarget(new Object()); // any non‑null value

        // 3. Mock the ReferenceTracker to return the actual target when asked.
        ReferenceTracker mockTracker = Mockito.mock(ReferenceTracker.class);
        Mockito.when(mockTracker.getOrThrow(42L)).thenReturn(actualTarget);

        // 4. Mock the ReadOptions – we do not need any injector handling for this test.
        ReadOptions mockReadOptions = Mockito.mock(ReadOptions.class);
        Mockito.when(mockReadOptions.getDeepInjectorMap(Mockito.any(Class.class)))
               .thenReturn(null); // no injectors

        // 5. Mock the Converter – not used in this particular branch.
        Converter mockConverter = Mockito.mock(Converter.class);

        // 6. Create a spy of MapResolver so we can inject the mocks.
        MapResolver resolver = Mockito.spy(new MapResolver());

        // Stub the protected accessor methods.
        Mockito.doReturn(mockReadOptions).when(resolver).getReadOptions();
        Mockito.doReturn(mockTracker).when(resolver).getReferences();
        Mockito.doReturn(mockConverter).when(resolver).getConverter();

        // Stub push() – the method is called for nested JsonObjects but we do not
        // need any side‑effects for this test.
        Mockito.doNothing().when(resolver).push(Mockito.any(JsonObject.class));

        // ----- Act -------------------------------------------------------------

        resolver.traverseFields(root);

        // ----- Assert ----------------------------------------------------------

        // The placeholder should have been replaced by the actual target.
        Object result = root.get("refField");
        assertThat("Field should be replaced with the referenced JsonObject",
                result, sameInstance(actualTarget));

        // The root JsonObject's target must be cleared (set to null) by the method.
        assertNull("Root JsonObject target must be cleared after traversal",
                root.getTarget());
    }
}
