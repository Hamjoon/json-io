package com.cedarsoftware.io;

import com.cedarsoftware.io.reflect.Accessor;
import com.cedarsoftware.io.reflect.AccessorFactory;
import com.cedarsoftware.io.reflect.factories.GetMethodAccessorFactory;
import com.cedarsoftware.io.reflect.factories.IsMethodAccessorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.MethodFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.reflect.filters.method.DefaultMethodFilter;
import com.cedarsoftware.io.reflect.filters.method.NamedMethodFilter;
import com.cedarsoftware.util.ClassValueMap;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.Writer;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class WriteOptionsBuilderTest {

    /** Simple POJO used by many tests */
    public static class SimpleBean {
        private int intValue = 42;
        private String hidden = "secret";

        public int getIntValue() {
            return intValue;
        }

        // non‑standard getter for hidden field
        public String fetchHidden() {
            return hidden;
        }
    }

    /** Dummy JsonClassWriter used to verify custom writer handling */
    public static class DummyWriter implements JsonWriter.JsonClassWriter {
        @Override public void write(Object o, boolean showType, Writer output, WriterContext context) {}
        @Override public boolean hasPrimitiveForm(WriterContext context) { return false; }
        @Override public void writePrimitiveForm(Object o, Writer output, WriterContext context) {}
        @Override public String getTypeName(Object o) { return "dummy"; }
    }

    /** A method filter that blocks any method named "getIntValue" */
    public static class BlockIntValueMethodFilter implements MethodFilter {
        @Override public boolean filter(Class<?> clazz, String methodName) {
            return "getIntValue".equals(methodName);
        }
    }

    /** A field filter that blocks any field named "hidden" */
    public static class BlockHiddenFieldFilter implements FieldFilter {
        @Override public boolean filter(Field field) {
            return "hidden".equals(field.getName());
        }
    }

    private WriteOptionsBuilder builder;

    @Before
    public void setUp() {
        builder = new WriteOptionsBuilder();
    }

    @After
    public void tearDown() {
        // Reset static alias map to avoid cross‑test contamination
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("*");
    }

    @Test
    public void testDefaultOptionsAreImmutableAfterBuild() {
        WriteOptions opts = new WriteOptionsBuilder().build();

        // All mutable collections should be unmodifiable
        assertThrows(UnsupportedOperationException.class,
                () -> opts.aliases().put("foo", "bar"));
        assertThrows(UnsupportedOperationException.class,
                () -> opts.getIncludedFields(String.class).add("x"));
        assertThrows(UnsupportedOperationException.class,
                () -> opts.getExcludedFields(String.class).add("y"));
        assertThrows(UnsupportedOperationException.class,
                () -> opts.getCustomOption("nonexistent"));
    }

    @Test
    public void testAddAndRemovePermanentAlias() {
        WriteOptionsBuilder.addPermanentAlias(List.class, "ListAlias");
        WriteOptions opts = new WriteOptionsBuilder().build();

        assertEquals("ListAlias", opts.getTypeNameAlias(List.class.getName()));
        assertEquals("ListAlias", opts.aliases().get(List.class.getName()));

        // Removing by pattern should delete the entry
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("java.util.*List");
        WriteOptions opts2 = new WriteOptionsBuilder().build();
        assertEquals(List.class.getName(), opts2.getTypeNameAlias(List.class.getName()));
    }

    @Test
    public void testAddAliasViaBuilderAndDuplicateKeyDetection() {
        WriteOptionsBuilder b = new WriteOptionsBuilder();
        b.aliasTypeName(ArrayList.class, "AList");
        WriteOptions opts = b.build();

        assertEquals("AList", opts.getTypeNameAlias(ArrayList.class.getName()));

        // Adding the same class again should cause IllegalArgumentException from Convention.throwIfKeyExists
        assertThrows(IllegalArgumentException.class,
                () -> new WriteOptionsBuilder().aliasTypeName(ArrayList.class, "Other"));
    }

    @Test
    public void testAddAndRemoveFieldAndMethodFilters() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addFieldFilter("blockHidden", new BlockHiddenFieldFilter())
                .addMethodFilter("blockInt", new BlockIntValueMethodFilter());

        // Ensure filters are present
        WriteOptions opts = b.build();
        assertThat(opts.getClass().getDeclaredField("fieldFilters").get(opts), hasKey("blockHidden"));
        assertThat(opts.getClass().getDeclaredField("methodFilters").get(opts), hasKey("blockInt"));

        // Remove them and verify they disappear
        b.removeFieldFilter("blockHidden");
        b.removeMethodFilter("blockInt");
        WriteOptions opts2 = b.build();
        assertFalse(opts2.getClass().getDeclaredField("fieldFilters").get(opts2).toString().contains("blockHidden"));
        assertFalse(opts2.getClass().getDeclaredField("methodFilters").get(opts2).toString().contains("blockInt"));
    }

    @Test
    public void testAddAndRemoveAccessorFactory() {
        AccessorFactory customFactory = new GetMethodAccessorFactory(); // reuse existing
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addAccessorFactory("customGet", customFactory);

        WriteOptions opts = b.build();
        assertThat(opts.getClass().getDeclaredField("accessorFactories").get(opts), hasKey("customGet"));

        // Now remove it
        b.removeAccessorFactory("customGet");
        WriteOptions opts2 = b.build();
        assertFalse(opts2.getClass().getDeclaredField("accessorFactories").get(opts2).toString().contains("customGet"));
    }

    @Test
    public void testBuilderOptionsToggle() {
        WriteOptions opts = new WriteOptionsBuilder()
                .prettyPrint(true)
                .shortMetaKeys(true)
                .writeLongsAsStrings(true)
                .skipNullFields(true)
                .forceMapOutputAsTwoArrays(true)
                .allowNanAndInfinity(true)
                .showTypeInfoAlways()
                .closeStream(false)
                .build();

        assertTrue(opts.isPrettyPrint());
        assertTrue(opts.isShortMetaKeys());
        assertTrue(opts.isWriteLongsAsStrings());
        assertTrue(opts.isSkipNullFields());
        assertTrue(opts.isForceMapOutputAsTwoArrays());
        assertTrue(opts.isAllowNanAndInfinity());
        assertTrue(opts.isAlwaysShowingType());
        assertFalse(opts.isCloseStream());
    }

    @Test
    public void testCustomOptionAddAndRemove() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addCustomOption("myKey", 123)
                .addCustomOption("another", "value");

        WriteOptions opts = b.build();
        assertEquals(123, opts.getCustomOption("myKey"));
        assertEquals("value", opts.getCustomOption("another"));

        // Setting to null should remove the entry
        b.addCustomOption("myKey", null);
        WriteOptions opts2 = b.build();
        assertNull(opts2.getCustomOption("myKey"));
        assertEquals("value", opts2.getCustomOption("another"));
    }

    @Test
    public void testAddPermanentNonRefAndCheckIsNonReferenceable() {
        WriteOptionsBuilder.addPermanentNonRef(Set.class);
        WriteOptions opts = new WriteOptionsBuilder().build();

        assertTrue(opts.isNonReferenceableClass(Set.class)); // Set added as non‑ref
        // Primitive wrapper should be non‑ref by default
        assertTrue(opts.isNonReferenceableClass(Integer.class));
        // Not in list and not a known immutable should be false
        assertFalse(opts.isNonReferenceableClass(SimpleBean.class));
    }

    @Test
    public void testAddPermanentWriterAndLookup() {
        WriteOptionsBuilder.addPermanentWriter(DummyWriter.class, new DummyWriter());
        WriteOptions opts = new WriteOptionsBuilder().build();

        // The custom writer should be returned for its class
        JsonWriter.JsonClassWriter writer = opts.getCustomWriter(DummyWriter.class);
        assertNotNull(writer);
        assertEquals(DummyWriter.class, writer.getClass());
    }

    @Test
    public void testAddPermanentNonStandardGetterAndAccessorUse() {
        // Register non‑standard getter for SimpleBean.hidden -> fetchHidden()
        WriteOptionsBuilder.addPermanentNonStandardGetter(SimpleBean.class, "hidden", "fetchHidden");

        WriteOptions opts = new WriteOptionsBuilder().build();
        List<Accessor> accessors = opts.getAccessorsForClass(SimpleBean.class);

        // Find accessor for "hidden" field – should be a method accessor using fetchHidden()
        Optional<Accessor> hiddenAcc = accessors.stream()
                .filter(a -> "hidden".equals(a.getActualFieldName()))
                .findFirst();

        assertTrue(hiddenAcc.isPresent());
        Accessor acc = hiddenAcc.get();
        assertTrue(acc.isMethod());
        assertEquals("fetchHidden", acc.getFieldOrMethodName());
    }

    @Test
    public void testAddAndRemovePermanentFieldFilterAffectsBuilder() {
        // Add a permanent static field filter (already added in static block, but add another custom one)
        WriteOptionsBuilder.addPermanentFieldFilter("blockHidden", new BlockHiddenFieldFilter());

        WriteOptions opts = new WriteOptionsBuilder().build();
        // The filter should be present
        assertThat(opts.getClass().getDeclaredField("fieldFilters").get(opts), hasKey("blockHidden"));

        // Remove it via the static method (no direct remove method, so simulate by removing from map)
        WriteOptionsBuilder.BASE_FIELD_FILTERS.remove("blockHidden");
        WriteOptions opts2 = new WriteOptionsBuilder().build();
        assertFalse(((Map<?, ?>) opts2.getClass().getDeclaredField("fieldFilters").get(opts2)).containsKey("blockHidden"));
    }

    @Test
    public void testDeepDeclaredFieldsRespectsInclusionAndExclusion() {
        // Exclude the field "intValue" permanently for SimpleBean
        WriteOptionsBuilder.addPermanentExcludedField(SimpleBean.class, "intValue");

        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addIncludedField(SimpleBean.class, "hidden") // explicit include
                .addExcludedField(SimpleBean.class, "intValue"); // redundant but ensures builder handling

        WriteOptions opts = b.build();
        Map<String, Field> fields = opts.getDeepDeclaredFields(SimpleBean.class);

        // "intValue" should be absent because it's excluded
        assertFalse(fields.containsKey("intValue"));
        // "hidden" should be present because it is explicitly included
        assertTrue(fields.containsKey("hidden"));
    }

    @Test
    public void testLruSizeAdjustmentAndCacheReset() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .lruSize(5);

        WriteOptions opts = b.build();
        assertEquals(5, opts.getLruSize());

        // Accessors cache should be recreated with new size
        List<Accessor> acc1 = opts.getAccessorsForClass(SimpleBean.class);
        assertNotNull(acc1);
        // Force a change in size again and ensure caches are cleared without exception
        b.lruSize(10);
        WriteOptions opts2 = b.build();
        assertEquals(10, opts2.getLruSize());
        List<Accessor> acc2 = opts2.getAccessorsForClass(SimpleBean.class);
        assertNotNull(acc2);
    }

    @Test
    public void testIsoAndLongDateFormatsChangeCustomWriter() {
        WriteOptionsBuilder isoBuilder = new WriteOptionsBuilder().isoDateFormat();
        WriteOptions isoOpts = isoBuilder.build();
        assertTrue(isoOpts.isCustomWrittenClass(Date.class));
        assertFalse(isoOpts.isLongDateFormat());

        WriteOptionsBuilder longBuilder = new WriteOptionsBuilder().longDateFormat();
        WriteOptions longOpts = longBuilder.build();
        assertTrue(longOpts.isCustomWrittenClass(Date.class));
        assertTrue(longOpts.isLongDateFormat());
    }

    @Test
    public void testShowTypeInfoSettingsMutuallyExclusive() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .showTypeInfoAlways()
                .showTypeInfoNever()
                .showTypeInfoMinimal();

        WriteOptions opts = b.build();
        // The last call should win (minimal)
        assertTrue(opts.isMinimalShowingType());
        assertFalse(opts.isAlwaysShowingType());
        assertFalse(opts.isNeverShowingType());
    }

    @Test
    public void testAddNamedMethodFilterBlocksSpecificMethod() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .addNamedMethodFilter("blockFetchHidden", SimpleBean.class, "fetchHidden");

        WriteOptions opts = b.build();
        List<Accessor> accessors = opts.getAccessorsForClass(SimpleBean.class);
        // The accessor for "hidden" should now be a field accessor because the method is filtered
        Optional<Accessor> hiddenAcc = accessors.stream()
                .filter(a -> "hidden".equals(a.getActualFieldName()))
                .findFirst();

        assertTrue(hiddenAcc.isPresent());
        Accessor acc = hiddenAcc.get();
        assertFalse(acc.isMethod()); // field accessor expected
    }

    @Test
    public void testAddAndRemoveCustomWrittenClassesCollection() {
        Map<Class<?>, JsonWriter.JsonClassWriter> map = new HashMap<>();
        map.put(DummyWriter.class, new DummyWriter());

        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .setCustomWrittenClasses(map);

        WriteOptions opts = b.build();
        assertTrue(opts.isCustomWrittenClass(DummyWriter.class));

        // Adding another writer should not replace the previous map because setCustomWrittenClasses clears first
        b.addCustomWrittenClass(String.class, new DummyWriter());
        WriteOptions opts2 = b.build();
        assertTrue(opts2.isCustomWrittenClass(String.class));
        // DummyWriter should still be present
        assertTrue(opts2.isCustomWrittenClass(DummyWriter.class));
    }

    @Test
    public void testEnumWriterConfiguration() {
        WriteOptionsBuilder b = new WriteOptionsBuilder()
                .writeEnumAsJsonObject(true); // set enum writer to nullWriter and enable public fields only

        WriteOptions opts = b.build();
        assertEquals(WriteOptionsBuilder.DefaultWriteOptions.nullWriter, ((WriteOptionsBuilder.DefaultWriteOptions) opts).enumWriter);
        assertTrue(((WriteOptionsBuilder.DefaultWriteOptions) opts).enumPublicFieldsOnly);
    }

    @Test
    public void testAddPermanentAccessorFactoryAndFactoryOrder() {
        // Create a dummy factory that always returns a method accessor for a known field
        AccessorFactory dummyFactory = new AccessorFactory() {
            @Override
            public Accessor buildAccessor(Field field, Map<Class<?>, Map<String, String>> nonStandardGetters, String uniqueFieldName) {
                if ("intValue".equals(field.getName())) {
                    return Accessor.createMethodAccessor(field, "getIntValue", uniqueFieldName);
                }
                return null;
            }
        };
        WriteOptionsBuilder.addPermanentAccessorFactory("dummy", dummyFactory);

        WriteOptions opts = new WriteOptionsBuilder().build();
        List<Accessor> accessors = opts.getAccessorsForClass(SimpleBean.class);
        // The accessor for intValue should be a method accessor created by dummyFactory
        Optional<Accessor> intAcc = accessors.stream()
                .filter(a -> "intValue".equals(a.getActualFieldName()))
                .findFirst();

        assertTrue(intAcc.isPresent());
        assertTrue(intAcc.get().isMethod());
        assertEquals("getIntValue", intAcc.get().getFieldOrMethodName());
    }

    @Test
    public void testRemoveAliasTypeNamesMatchingWildcard() {
        WriteOptionsBuilder.addPermanentAlias(Map.class, "MapAlias");
        WriteOptionsBuilder.addPermanentAlias(HashMap.class, "HashMapAlias");
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("java.util.Hash*");

        WriteOptions opts = new WriteOptionsBuilder().build();
        assertEquals("MapAlias", opts.getTypeNameAlias(Map.class.getName()));
        // HashMap entry should be gone
        assertEquals(HashMap.class.getName(), opts.getTypeNameAlias(HashMap.class.getName()));
    }

    @Test
    public void testClearCachesEffect() {
        WriteOptions opts = new WriteOptionsBuilder().build();
        // Populate caches
        opts.getAccessorsForClass(SimpleBean.class);
        opts.getDeepDeclaredFields(SimpleBean.class);
        // Clear them
        opts.clearCaches();

        // After clear, caches should be empty (no direct API, but we can verify by accessing again)
        // The second call should rebuild without throwing
        List<Accessor> acc = opts.getAccessorsForClass(SimpleBean.class);
        Map<String, Field> fields = opts.getDeepDeclaredFields(SimpleBean.class);
        assertNotNull(acc);
        assertNotNull(fields);
    }
}
