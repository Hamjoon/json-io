package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Injector;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link MapResolver#traverseFields(JsonObject)} method.
 */
public class MapResolver_traverseFields_2_SBDTest {

    /**
     * Covers the main branches inside {@code traverseFields}:
     * <ul>
     *   <li>null RHS values</li>
     *   <li>array RHS values (pushes a JsonObject representing the array)</li>
     *   <li>JsonObject RHS with a @ref (replaces with the referenced object)</li>
     *   <li>JsonObject RHS with a non‑referenceable class (converts the value)</li>
     *   <li>primitive conversion via an {@link Injector}</li>
     * </ul>
     */
    @Test
    public void testTraverseFields() {
        // ---------- Mocks & Stubs ----------
        // ReadOptions mock – supplies injector map and non‑referenceable‑class info
        ReadOptions readOptions = Mockito.mock(ReadOptions.class);
        // Converter mock – used for all type conversions
        Converter converter = Mockito.mock(Converter.class);
        // Injector for a primitive int field named "num"
        @SuppressWarnings("unchecked")
        Injector<Integer> intInjector = Mockito.mock(Injector.class);
        Mockito.when(intInjector.getType()).thenReturn((Class) int.class);
        // Injector for a non‑referenceable class field named "nonRef"
        @SuppressWarnings("unchecked")
        Injector<Integer> nonRefInjector = Mockito.mock(Injector.class);
        Mockito.when(nonRefInjector.getType()).thenReturn(Integer.class);
        // Build the injector map returned by readOptions
        Map<String, Injector> injectorMap = new HashMap<>();
        injectorMap.put("num", intInjector);
        injectorMap.put("nonRef", nonRefInjector);
        Mockito.when(readOptions.getDeepInjectorMap(Mockito.any(Class.class))).thenReturn(injectorMap);
        // non‑referenceable class check – only true for Integer.class in this test
        Mockito.when(readOptions.isNonReferenceableClass(Integer.class)).thenReturn(true);
        Mockito.when(readOptions.isNonReferenceableClass(int.class)).thenReturn(false);
        // Converter behaviour
        Mockito.when(converter.convert("42", int.class)).thenReturn(42);
        Mockito.when(converter.convert("123", Integer.class)).thenReturn(123);

        // ---------- Test MapResolver subclass ----------
        class TestMapResolver extends MapResolver {
            private final ReadOptions ro;
            private final Converter conv;
            private final ReferenceTracker tracker;
            private final Map<Long, JsonObject> refs = new HashMap<>();
            private final List<JsonObject> pushed = new ArrayList<>();

            TestMapResolver(ReadOptions ro, ReferenceTracker tracker, Converter conv) {
                super(ro, tracker, conv);
                this.ro = ro;
                this.tracker = tracker;
                this.conv = conv;
            }

            @Override
            protected ReadOptions getReadOptions() {
                return ro;
            }

            @Override
            protected Converter getConverter() {
                return conv;
            }

            @Override
            protected Map<Long, JsonObject> getReferences() {
                return refs;
            }

            @Override
            protected void push(JsonObject obj) {
                pushed.add(obj);
            }

            List<JsonObject> getPushed() {
                return pushed;
            }
        }

        // ReferenceTracker mock – not used directly in this test but required by the constructor
        ReferenceTracker referenceTracker = Mockito.mock(ReferenceTracker.class);

        TestMapResolver resolver = new TestMapResolver(readOptions, referenceTracker, converter);

        // ---------- Build the JsonObject to be traversed ----------
        JsonObject root = new JsonObject();

        // 1. null RHS
        root.put("nullField", null);

        // 2. array RHS
        Object[] array = new Object[]{"a", "b"};
        root.put("arrayField", array);

        // 3. JsonObject RHS with @ref
        JsonObject referenced = new JsonObject();
        referenced.put("inner", "value");
        resolver.getReferences().put(5L, referenced);          // the object that @ref should resolve to
        JsonObject refHolder = new JsonObject();
        refHolder.setReferenceId(5L);                         // this JsonObject represents {"@ref":5}
        root.put("refField", refHolder);

        // 4. JsonObject RHS that is a non‑referenceable class (needs conversion)
        JsonObject nonRefHolder = new JsonObject();
        nonRefHolder.setValue("123");                         // raw JSON value
        root.put("nonRef", nonRefHolder);

        // 5. Primitive conversion via injector (String -> int)
        root.put("num", "42");

        // ---------- Execute the method under test ----------
        resolver.traverseFields(root);

        // ---------- Assertions ----------
        // 1. null field stays null
        assertThat(root.get("nullField"), is(nullValue()));

        // 2. array field is unchanged and an array JsonObject was pushed
        assertThat(root.get("arrayField"), sameInstance(array));
        assertThat(resolver.getPushed(), hasSize(1));
        JsonObject pushedArray = resolver.getPushed().get(0);
        assertThat(pushedArray.getJsonArray(), is(array));

        // 3. @ref field was replaced with the referenced JsonObject
        assertThat(root.get("refField"), sameInstance(referenced));

        // 4. non‑referenceable class field was converted (value inside the JsonObject)
        JsonObject afterNonRef = (JsonObject) root.get("nonRef");
        assertThat(afterNonRef.getValue(), is((Object) 123));

        // 5. primitive conversion via injector
        assertThat(root.get("num"), is((Object) 42));

        // Ensure the target of the root JsonObject is cleared as the method does at the end
        assertThat(root.getTarget(), is(nullValue()));
    }
}
