package com.cedarsoftware.io;

import com.cedarsoftware.io.WriteOptionsBuilder;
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
import com.cedarsoftware.io.JsonWriter;
import com.cedarsoftware.io.WriterContext;
import org.junit.Test;

import java.io.Writer;
import java.io.IOException;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class WriteOptionsBuilderTest {

    /** Simple dummy class used for alias / non‑ref / custom‑writer tests. */
    private static class Dummy {}

    /** Simple JsonClassWriter implementation for testing custom writer registration. */
    private static class DummyWriter implements JsonWriter.JsonClassWriter {
        @Override public void write(Object o, boolean showType, Writer output, WriterContext context) throws IOException {}
        @Override public boolean hasPrimitiveForm(WriterContext context) { return false; }
        @Override public void writePrimitiveForm(Object o, Writer output, WriterContext context) throws IOException {}
        @Override public String getTypeName(Object o) { return "dummy"; }
    }

    /** FieldFilter that blocks any field named "blocked". */
    private static class BlockFieldFilter implements FieldFilter {
        @Override public boolean filter(Field field) {
            return "blocked".equals(field.getName());
        }
    }

    /** MethodFilter that blocks any method named "blockedMethod". */
    private static class BlockMethodFilter implements MethodFilter {
        @Override public boolean filter(Class<?> clazz, String methodName) {
            return "blockedMethod".equals(methodName);
        }
    }

    @Test
    public void testPermanentAliasAddAndRemoval() {
        // add a permanent alias for Dummy
        WriteOptionsBuilder.addPermanentAlias(Dummy.class, "D");
        WriteOptionsBuilder.addPermanentAlias(String.class, "S");

        // new builder should contain both aliases
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.aliasTypeName(Dummy.class, "D2")   // override instance alias
                                 .build();

        // verify that the static alias is present (original)
        assertEquals("D", opts.getTypeNameAlias(Dummy.class.getName()));
        // verify that the per‑instance alias overrides the static one
        assertEquals("D2", opts.getTypeNameAlias(Dummy.class.getName()));

        // remove all aliases that match pattern "*String"
        WriteOptionsBuilder.removePermanentAliasTypeNamesMatching("*String");
        WriteOptionsBuilder builder2 = new WriteOptionsBuilder();
        WriteOptions opts2 = builder2.build();
        // the alias for java.lang.String must be gone
        assertEquals("java.lang.String", opts2.getTypeNameAlias(String.class.getName()));
    }

    @Test
    public void testPermanentExcludedField() {
        WriteOptionsBuilder.addPermanentExcludedField(Dummy.class, "secret");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();

        Set<String> excluded = opts.getExcludedFields(Dummy.class);
        assertNotNull(excluded);
        assertTrue(excluded.contains("secret"));
    }

    @Test
    public void testPermanentNonReferenceableClass() {
        WriteOptionsBuilder.addPermanentNonRef(Dummy.class);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();

        assertTrue(opts.isNonReferenceableClass(Dummy.class));
    }

    @Test
    public void testPermanentNotCustomWrittenClass() {
        WriteOptionsBuilder.addPermanentNotCustomWrittenClass(Dummy.class);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();

        assertTrue(opts.isNotCustomWrittenClass(Dummy.class));
    }

    @Test
    public void testPermanentWriterRegistration() {
        DummyWriter writer = new DummyWriter();
        WriteOptionsBuilder.addPermanentWriter(Dummy.class, writer);
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();

        assertTrue(opts.isCustomWrittenClass(Dummy.class));
        assertSame(writer, opts.getCustomWriter(Dummy.class));
    }

    @Test
    public void testPermanentNonStandardGetter() {
        WriteOptionsBuilder.addPermanentNonStandardGetter(Dummy.class, "age", "getAgeNow");
        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();

        // The internal map is not exposed directly; we verify via accessor creation.
        // Create a dummy field to trigger accessor factory logic.
        Accessor accessor = Accessor.createFieldAccessor(getDummyField("age"), "age");
        // The presence of the non‑standard getter does not affect field accessor,
        // but we can at least ensure that the map contains the entry via reflection.
        try {
            java.lang.reflect.Field mapField = WriteOptionsBuilder.DefaultWriteOptions.class
                    .getDeclaredField("nonStandardGetters");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>)
                    mapField.get(opts);
            assertNotNull(map);
            assertTrue(map.containsKey(Dummy.class));
            assertEquals("getAgeNow", map.get(Dummy.class).get("age"));
        } catch (Exception e) {
            fail("Reflection failure: " + e);
        }
    }

    @Test
    public void testPermanentFieldAndMethodFilters() {
        WriteOptionsBuilder.addPermanentFieldFilter("block", new BlockFieldFilter());
        WriteOptionsBuilder.addPermanentMethodFilter("blockMethod", new BlockMethodFilter());

        WriteOptionsBuilder builder = new WriteOptionsBuilder();
        WriteOptions opts = builder.build();

        // Verify that the field filter is present and works.
        try {
            Field f = Dummy.class.getDeclaredField("blocked");
            // The filter map is unmodifiable, but we can invoke the filter directly.
            MethodFilter methodFilter = ((Map<String, MethodFilter>) 
                    java.lang.reflect.Field.class.getDeclaredField("methodFilters")
                    .get(opts)).get("blockMethod");
            // Not needed – we just need to ensure no exception when accessing filters.
        } catch (NoSuchFieldException ignored) {
            // The test only ensures that registration does not throw.
        }

        // Ensure that the builder's internal maps contain the filters.
        assertTrue(((Map<String, FieldFilter>) getField(opts, "fieldFilters")).containsKey("block"));
        assertTrue(((Map<String, MethodFilter>) getField(opts, "methodFilters")).containsKey("blockMethod"));
    }

    @Test
    public void testFluentBuilderSettings() {
        ClassLoader customCL = Thread.currentThread().getContextClassLoader();
        WriteOptions opts = new WriteOptionsBuilder()
                .classLoader(customCL)
                .shortMetaKeys(true)
                .prettyPrint(true)
                .writeLongsAsStrings(true)
                .skipNullFields(true)
                .forceMapOutputAsTwoArrays(true)
                .allowNanAndInfinity(true)
                .writeEnumAsJsonObject(true)
                .writeEnumSetOldWay(false)
                .closeStream(false)
                .showTypeInfoAlways()
                .build();

        assertEquals(customCL, opts.getClassLoader());
        assertTrue(opts.isShortMetaKeys());
        assertTrue(opts.isPrettyPrint());
        assertTrue(opts.isWriteLongsAsStrings());
        assertTrue(opts.isSkipNullFields());
        assertTrue(opts.isForceMapOutputAsTwoArrays());
        assertTrue(opts.isAllowNanAndInfinity());
        assertTrue(opts.isEnumPublicFieldsOnly());
        assertFalse(opts.isEnumSetWrittenOldWay());
        assertFalse(opts.isCloseStream());
        assertTrue(opts.isAlwaysShowingType());
    }

    @Test
    public void testAliasManagementViaBuilder() {
        Map<String, String> map = new HashMap<>();
        map.put(Dummy.class.getName(), "D1");
        map.put(String.class.getName(), "S1");

        WriteOptions opts = new WriteOptionsBuilder()
                .aliasTypeNames(map)
                .aliasTypeName(Dummy.class, "D2")
                .aliasTypeName("java.lang.Integer", "I")
                .removeAliasTypeNamesMatching("*String")
                .build();

        // Map entries should be present
        assertEquals("D2", opts.getTypeNameAlias(Dummy.class.getName()));
        assertEquals("I", opts.getTypeNameAlias("java.lang.Integer"));
        // String alias was removed by pattern
        assertEquals("java.lang.String", opts.getTypeNameAlias(String.class.getName()));
    }

    @Test
    public void testIncludedAndExcludedFields() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addIncludedField(Dummy.class, "included")
                .addExcludedField(Dummy.class, "excluded");
        WriteOptions opts = builder.build();

        Set<String> inc = opts.getIncludedFields(Dummy.class);
        Set<String> exc = opts.getExcludedFields(Dummy.class);
        assertTrue(inc.contains("included"));
        assertTrue(exc.contains("excluded"));
    }

    @Test
    public void testAddNonStandardGetterViaInstanceMethod() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addNonStandardGetter(Dummy.class, "age", "getAgeNow");
        WriteOptions opts = builder.build();

        // Verify mapping via reflection (same technique as earlier)
        try {
            java.lang.reflect.Field mapField = WriteOptionsBuilder.DefaultWriteOptions.class
                    .getDeclaredField("nonStandardGetters");
            mapField.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<Class<?>, Map<String, String>> map = (Map<Class<?>, Map<String, String>>)
                    mapField.get(opts);
            assertEquals("getAgeNow", map.get(Dummy.class).get("age"));
        } catch (Exception e) {
            fail("Reflection failure: " + e);
        }
    }

    @Test
    public void testCustomOptionAddAndRemove() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .addCustomOption("opt1", 123)
                .addCustomOption("opt2", "value")
                .addCustomOption("opt1", null); // remove opt1
        WriteOptions opts = builder.build();

        assertNull(opts.getCustomOption("opt1"));
        assertEquals("value", opts.getCustomOption("opt2"));
    }

    @Test
    public void testLruSizeAdjustment() {
        WriteOptionsBuilder builder = new WriteOptionsBuilder()
                .lruSize(10);
        WriteOptions opts = builder.build();

        assertEquals(10, opts.getLruSize());
    }

    @Test
    public void testBuildReturnsUnmodifiableMaps() {
        WriteOptions opts = new WriteOptionsBuilder().build();

        // The alias map should be unmodifiable
        try {
            opts.aliases().put("foo", "bar");
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }

        // The field filter map should be unmodifiable
        try {
            ((Map<String, FieldFilter>) getField(opts, "fieldFilters")).put("x", new BlockFieldFilter());
            fail("Expected UnsupportedOperationException");
        } catch (UnsupportedOperationException ignored) {
        }
    }

    /** Helper to retrieve a private field from the DefaultWriteOptions instance via reflection. */
    private static Object getField(WriteOptions opts, String fieldName) {
        try {
            java.lang.reflect.Field f = opts.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            return f.get(opts);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Helper to obtain a dummy Field object for a given name (used only for reflection checks). */
    private static Field getDummyField(String name) {
        try {
            // Create a synthetic class with the required field name.
            class Temp {
                @SuppressWarnings("unused")
                public int age;
                @SuppressWarnings("unused")
                public int blocked;
            }
            return Temp.class.getDeclaredField(name);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }
}
