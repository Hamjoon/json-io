package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit test for {@link ObjectResolver#traverseFields(JsonObject)}.
 * <p>
 * The test verifies that:
 * <ul>
 *   <li>The JsonObject is marked as finished.</li>
 *   <li>The appropriate {@link Injector} is looked‑up from the {@link ReadOptions}
 *       deep‑injector map.</li>
 *   <li>{@link ObjectResolver#assignField(JsonObject, Injector, Object)} is invoked
 *       for a matching injector.</li>
 *   <li>No missing‑field handler is invoked when the injector exists.</li>
 * </ul>
 */
public class ObjectResolver_traverseFields_1_SBDTest {

    /** Simple POJO used as the target of the JsonObject. */
    public static class Dummy {
        public String field;
    }

    @Test
    public void testTraverseFields() throws Exception {
        // ----- Arrange ---------------------------------------------------------

        // 1. The target object that will receive the injected value.
        Dummy target = new Dummy();

        // 2. A JsonObject mock that pretends to contain a single entry: "field" -> "value".
        JsonObject jsonObj = mock(JsonObject.class);
        when(jsonObj.isFinished()).thenReturn(false);
        when(jsonObj.getTarget()).thenReturn(target);

        Map<String, Object> backingMap = new HashMap<>();
        backingMap.put("field", "value");               // key = field name, value = JSON value
        Set<Map.Entry<String, Object>> entrySet = backingMap.entrySet();
        when(jsonObj.entrySet()).thenReturn(entrySet);

        // 3. Mock Injector that would be used for the "field" property.
        Injector injector = mock(Injector.class);
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("field", injector);

        // 4. Mock ReadOptions to return the injector map and no missing‑field handler.
        ReadOptions readOptions = mock(ReadOptions.class);
        when(readOptions.getDeepInjectorMap(Dummy.class)).thenReturn(injectorMap);
        when(readOptions.getMissingFieldHandler()).thenReturn(null);

        // 5. Mock the other constructor arguments required by ObjectResolver.
        ReferenceTracker referenceTracker = mock(ReferenceTracker.class);
        Converter converter = mock(Converter.class);

        // 6. A concrete ObjectResolver that returns our mocked ReadOptions.
        class TestResolver extends ObjectResolver {
            private final ReadOptions ro;

            TestResolver(ReadOptions ro, ReferenceTracker rt, Converter cv) {
                super(ro, rt, cv);
                this.ro = ro;
            }

            @Override
            public ReadOptions getReadOptions() {
                return ro;
            }
        }

        // 7. Spy on the resolver so we can verify internal method calls.
        TestResolver resolver = spy(new TestResolver(readOptions, referenceTracker, converter));

        // ----- Act -------------------------------------------------------------

        resolver.traverseFields(jsonObj);

        // ----- Assert ----------------------------------------------------------

        // JsonObject should be marked as finished.
        verify(jsonObj, times(1)).setFinished();

        // assignField should be called exactly once with the correct arguments.
        ArgumentCaptor<JsonObject> jsonCaptor = ArgumentCaptor.forClass(JsonObject.class);
        ArgumentCaptor<Injector> injCaptor = ArgumentCaptor.forClass(Injector.class);
        ArgumentCaptor<Object> rhsCaptor = ArgumentCaptor.forClass(Object.class);
        verify(resolver, times(1)).assignField(jsonCaptor.capture(),
                                               injCaptor.capture(),
                                               rhsCaptor.capture());

        assertSame("JsonObject passed to assignField must be the same instance",
                   jsonObj, jsonCaptor.getValue());
        assertSame("Injector passed to assignField must be the one from the map",
                   injector, injCaptor.getValue());
        assertEquals("RHS value passed to assignField must be the JSON value",
                     "value", rhsCaptor.getValue());

        // No missing‑field handler should be invoked.
        verify(resolver, never()).handleMissingField(any(JsonObject.class), any(), anyString());
    }
}
