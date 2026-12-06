package com.cedarsoftware.io;

import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class ReadOptionsBuilder_build_10_SBTest {

    @Test
    public void testBuild() throws Exception {
        // ------------------------------------------------------------
        // Arrange – create a builder and inject mutable collections
        // ------------------------------------------------------------
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // Access the private 'options' field inside the builder
        Field optionsField = ReadOptionsBuilder.class.getDeclaredField("options");
        optionsField.setAccessible(true);
        ReadOptions options = (ReadOptions) optionsField.get(builder);

        // ---- aliasTypeNames (Map<String,Class<?>>) -----------------
        Map<String, Class<?>> aliasMap = new HashMap<>();
        aliasMap.put("myAlias", String.class);
        setField(options, "aliasTypeNames", aliasMap);

        // ---- notCustomReadClasses (Set<Class<?>>) -----------------
        Set<Class<?>> notCustomSet = new HashSet<>();
        notCustomSet.add(Integer.class);
        setField(options, "notCustomReadClasses", notCustomSet);

        // ---- fieldFilters (List<FieldFilter>) --------------------
        List<FieldFilter> filterList = new ArrayList<>();
        FieldFilter mockFilter = Mockito.mock(FieldFilter.class);
        filterList.add(mockFilter);
        setField(options, "fieldFilters", filterList);

        // ---- injectorFactories (List<InjectorFactory>) ----------
        List<InjectorFactory> injectorList = new ArrayList<>();
        InjectorFactory mockInjector = Mockito.mock(InjectorFactory.class);
        injectorList.add(mockInjector);
        setField(options, "injectorFactories", injectorList);

        // ---- customOptions (Map<String,Object>) ------------------
        Map<String, Object> customOpts = new HashMap<>();
        customOpts.put("optKey", "optValue");
        setField(options, "customOptions", customOpts);

        // ------------------------------------------------------------
        // Act – build the immutable ReadOptions instance
        // ------------------------------------------------------------
        ReadOptions built = builder.build();

        // ------------------------------------------------------------
        // Assert – each collection is now unmodifiable and contains
        // the values we inserted before the build.
        // ------------------------------------------------------------
        // aliasTypeNames
        Map<String, Class<?>> builtAlias = (Map<String, Class<?>>) getField(built, "aliasTypeNames");
        assertEquals(String.class, builtAlias.get("myAlias"));
        assertUnmodifiableMap(builtAlias);

        // notCustomReadClasses
        Set<Class<?>> builtNotCustom = (Set<Class<?>>) getField(built, "notCustomReadClasses");
        assertTrue(builtNotCustom.contains(Integer.class));
        assertUnmodifiableSet(builtNotCustom);

        // fieldFilters
        List<FieldFilter> builtFilters = (List<FieldFilter>) getField(built, "fieldFilters");
        assertEquals(1, builtFilters.size());
        assertSame(mockFilter, builtFilters.get(0));
        assertUnmodifiableList(builtFilters);

        // injectorFactories
        List<InjectorFactory> builtInjectors = (List<InjectorFactory>) getField(built, "injectorFactories");
        assertEquals(1, builtInjectors.size());
        assertSame(mockInjector, builtInjectors.get(0));
        assertUnmodifiableList(builtInjectors);

        // customOptions
        Map<String, Object> builtCustom = (Map<String, Object>) getField(built, "customOptions");
        assertEquals("optValue", builtCustom.get("optKey"));
        assertUnmodifiableMap(builtCustom);
    }

    // -----------------------------------------------------------------
    // Helper reflection utilities
    // -----------------------------------------------------------------
    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }

    // -----------------------------------------------------------------
    // Helper assertions for unmodifiable collections
    // -----------------------------------------------------------------
    private static void assertUnmodifiableMap(Map<?, ?> map) {
        try {
            ((Map) map).put(new Object(), new Object());
            fail("Expected UnsupportedOperationException for map");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    private static void assertUnmodifiableSet(Set<?> set) {
        try {
            ((Set) set).add(new Object());
            fail("Expected UnsupportedOperationException for set");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }

    private static void assertUnmodifiableList(List<?> list) {
        try {
            ((List) list).add(new Object());
            fail("Expected UnsupportedOperationException for list");
        } catch (UnsupportedOperationException expected) {
            // ok
        }
    }
}
