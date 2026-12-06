package com.cedarsoftware.io;
import com.cedarsoftware.io.Resolver;


import com.cedarsoftware.io.ReadOptionsBuilder;
import com.cedarsoftware.io.ReadOptions;
import com.cedarsoftware.io.JsonReader;
import com.cedarsoftware.io.reflect.Injector;
import com.cedarsoftware.io.reflect.InjectorFactory;
import com.cedarsoftware.io.reflect.factories.MethodInjectorFactory;
import com.cedarsoftware.io.reflect.filters.FieldFilter;
import com.cedarsoftware.io.reflect.filters.field.EnumFieldFilter;
import com.cedarsoftware.io.reflect.filters.field.StaticFieldFilter;
import com.cedarsoftware.io.factory.ArrayFactory;
import com.cedarsoftware.io.factory.EnumClassFactory;
import com.cedarsoftware.io.factory.ThrowableFactory;
import com.cedarsoftware.util.ClassUtilities;

import org.junit.Test;

import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ReadOptionsBuilderTest {

    /* ----------------------------------------------------------------------
     * Helper classes used in the tests
     * ---------------------------------------------------------------------- */

    /** Simple custom JsonClassReader used for testing addCustomReaderClass(). */
    public static class DummyReader implements JsonReader.JsonClassReader {
        @Override
        public Object read(Object jsonObj, JsonReader.Resolver resolver) {
            return "dummy";
        }
    }

    /** Simple POJO with a static and an instance field. */
    public static class StaticAndInstance {
        public static int STATIC_FIELD = 42;
        public int instanceField = 7;
    }

    /** POJO used to test injector map creation. */
    public static class SimplePojo {
        public String name;
        public int age;
    }

    /** Custom FieldFilter that filters out a field named "instanceField". */
    public static class InstanceFieldFilter implements FieldFilter {
        @Override
        public boolean filter(Field field) {
            return "instanceField".equals(field.getName());
        }
    }

    /** Simple custom MissingFieldHandler used for completeness. */
    public static class DummyMissingHandler implements JsonReader.MissingFieldHandler {
        @Override
        public void fieldMissing(Object object, String fieldName, Object value) {
            // no‑op
        }
    }

    /* ----------------------------------------------------------------------
     * 1.  Default options – immutability and basic getters
     * ---------------------------------------------------------------------- */
    @Test
    public void defaultOptionsAreImmutableAndCorrect() {
        ReadOptions def = ReadOptionsBuilder.getDefaultReadOptions();

        // defaults
        assertFalse(def.isAllowNanAndInfinity());
        assertTrue(def.isFailOnUnknownType());
        assertTrue(def.isCloseStream());
        assertEquals(1000, def.getMaxDepth());
        assertEquals(1000, def.getLruSize());
        assertEquals(ReadOptions.ReturnType.JAVA_OBJECTS, ((ReadOptionsBuilder.DefaultReadOptions)def).returnType);
        assertEquals(ReadOptions.Decimals.DOUBLE, ((ReadOptionsBuilder.DefaultReadOptions)def).decimalType);
        assertEquals(ReadOptions.Integers.LONG, ((ReadOptionsBuilder.DefaultReadOptions)def).integerType);

        // verify unmodifiable maps – any attempt to modify should throw
        try {
            ((ReadOptionsBuilder.DefaultReadOptions)def).aliasTypeNames.put("X", "Y");
            fail("aliasTypeNames should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}

        try {
            ((ReadOptionsBuilder.DefaultReadOptions)def).customReaderClasses.put(String.class, new DummyReader());
            fail("customReaderClasses should be unmodifiable");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* ----------------------------------------------------------------------
     * 2.  Alias handling – add, duplicate, and remove
     * ---------------------------------------------------------------------- */
    @Test
    public void aliasAddAndRemoveWorks() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();

        // add an alias via builder API
        builder.aliasTypeName(String.class, "Str");
        ReadOptions opts = builder.build();

        assertEquals("Str", opts.getTypeNameAlias(String.class.getName()));
        // unknown class name – still stored (warning logged internally)
        builder.aliasTypeName("com.unknown.DoesNotExist", "U");
        opts = builder.build();
        assertEquals("U", opts.getTypeNameAlias("com.unknown.DoesNotExist"));

        // duplicate alias – second assignment wins (warning logged)
        builder.aliasTypeName(Integer.class, "Num");
        builder.aliasTypeName(Long.class, "Num"); // same alias for a different class
        opts = builder.build();
        assertEquals(Long.class.getName(), opts.getTypeNameAlias("Num"));

        // remove by wildcard pattern
        builder.aliasTypeName("java.util.ArrayList", "ListAlias");
        builder.aliasTypeName("java.util.LinkedList", "ListAlias2");
        builder.removeAliasTypeNameMatching("java.util.*List");
        opts = builder.build();
        assertNull(opts.getTypeNameAlias("java.util.ArrayList"));
        assertNull(opts.getTypeNameAlias("java.util.LinkedList"));
    }

    /* ----------------------------------------------------------------------
     * 3.  Permanent alias API (static) and its removal
     * ---------------------------------------------------------------------- */
    @Test
    public void permanentAliasStaticMethodsInteractWithBuilder() {
        // add permanent alias for Integer
        ReadOptionsBuilder.addPermanentAlias(Integer.class, "IntAlias");

        // new builder should see the permanent alias
        ReadOptionsBuilder b1 = new ReadOptionsBuilder();
        assertEquals("IntAlias", b1.build().getTypeNameAlias(Integer.class.getName()));

        // remove using the static method with wildcard
        ReadOptionsBuilder.removePermanentAliasTypeNamesMatching("Int*");
        // a fresh builder should no longer have the alias
        ReadOptionsBuilder b2 = new ReadOptionsBuilder();
        assertNull(b2.build().getTypeNameAlias(Integer.class.getName()));
    }

    /* ----------------------------------------------------------------------
     * 4.  Coercion of classes
     * ---------------------------------------------------------------------- */
    @Test
    public void classCoercionIsRegisteredAndRetrievable() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.coerceClass("java.util.ArrayList", LinkedHashSet.class);
        ReadOptions opts = builder.build();

        assertTrue(opts.isClassCoerced(ArrayList.class));
        assertEquals(LinkedHashSet.class, opts.getCoercedClass(ArrayList.class));
    }

    /* ----------------------------------------------------------------------
     * 5.  Non‑referenceable class handling
     * ---------------------------------------------------------------------- */
    @Test
    public void nonReferenceableClassRegistrationWorks() {
        class DummyNonRef {}
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addNonReferenceableClass(DummyNonRef.class);
        ReadOptions opts = builder.build();

        assertTrue(opts.isNonReferenceableClass(DummyNonRef.class));
        // built‑in non‑referenceable types are also recognised
        assertTrue(opts.isNonReferenceableClass(String.class));
        assertTrue(opts.isNonReferenceableClass(Integer.class));
    }

    /* ----------------------------------------------------------------------
     * 6.  Not‑custom‑reader registration and detection
     * ---------------------------------------------------------------------- */
    @Test
    public void notCustomReaderRegistrationWorks() {
        class NotCustom {}
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addNotCustomReaderClass(NotCustom.class);
        ReadOptions opts = builder.build();

        assertTrue(opts.isNotCustomReaderClass(NotCustom.class));
        // a class that has a custom reader should not be on the not‑custom list by default
        assertFalse(opts.isNotCustomReaderClass(String.class));
    }

    /* ----------------------------------------------------------------------
     * 7.  Custom reader registration and lookup
     * ---------------------------------------------------------------------- */
    @Test
    public void customReaderRegistrationAndLookupWorks() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        builder.addCustomReaderClass(DummyReader.class, new DummyReader());
        ReadOptions opts = builder.build();

        assertTrue(opts.isCustomReaderClass(DummyReader.class));
        assertNotNull(opts.getCustomReader(DummyReader.class));
        assertEquals("dummy", opts.getCustomReader(DummyReader.class).read(null, null));
    }

    /* ----------------------------------------------------------------------
     * 8.  ClassFactory retrieval for special types (Throwable, Enum)
     * ---------------------------------------------------------------------- */
    @Test
    public void classFactorySpecialTypesAreProvided() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();

        // Throwable hierarchy
        JsonReader.ClassFactory tf = opts.getClassFactory(RuntimeException.class);
        assertNotNull(tf);
        assertTrue(tf instanceof ThrowableFactory);

        // Enum handling
        JsonReader.ClassFactory ef = opts.getClassFactory(Thread.State.class);
        assertNotNull(ef);
        assertTrue(ef instanceof EnumClassFactory);
    }

    /* ----------------------------------------------------------------------
     * 9.  Deep injector map creation and verification
     * ---------------------------------------------------------------------- */
    @Test
    public void deepInjectorMapContainsInjectorsForAllFields() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();

        Map<String, Injector> injectors = opts.getDeepInjectorMap(SimplePojo.class);
        assertThat(injectors.keySet(), containsInAnyOrder("name", "age"));

        Injector nameInjector = injectors.get("name");
        assertEquals("name", nameInjector.getName());
        assertEquals(String.class, nameInjector.getType());

        // perform a simple injection and verify the target object is modified
        SimplePojo pojo = new SimplePojo();
        nameInjector.inject(pojo, "John");
        assertEquals("John", pojo.name);
    }

    /* ----------------------------------------------------------------------
     * 10.  Deep declared fields – inheritance, static filter and custom filter
     * ---------------------------------------------------------------------- */
    @Test
    public void deepDeclaredFieldsRespectsStaticAndCustomFilters() {
        // Builder with default static filter
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        // add a custom filter that removes the instance field
        builder.addFieldFilter(new InstanceFieldFilter());

        ReadOptions opts = builder.build();

        Map<String, Field> fields = opts.getDeepDeclaredFields(StaticAndInstance.class);
        // static field must be filtered out by StaticFieldFilter
        assertFalse(fields.containsKey("STATIC_FIELD"));
        // instance field filtered out by our custom filter
        assertFalse(fields.containsKey("instanceField"));
    }

    /* ----------------------------------------------------------------------
     * 11.  Converter options – locale, charset, zone, true/false chars
     * ---------------------------------------------------------------------- */
    @Test
    public void converterOptionsCanBeConfigured() {
        Locale testLocale = Locale.GERMANY;
        ZoneId testZone = ZoneId.of("Europe/Paris");
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .setLocale(testLocale)
                .setZoneId(testZone)
                .setCharset(StandardCharsets.ISO_8859_1)
                .setTrueCharacter('Y')
                .setFalseCharacter('N');

        ReadOptions opts = builder.build();
        ReadOptionsBuilder.DefaultConverterOptions conv = (ReadOptionsBuilder.DefaultConverterOptions) opts.getConverterOptions();

        assertEquals(testLocale, conv.getLocale());
        assertEquals(testZone, conv.getZoneId());
        assertEquals(StandardCharsets.ISO_8859_1, conv.getCharset());
        assertEquals(Character.valueOf('Y'), conv.trueChar());
        assertEquals(Character.valueOf('N'), conv.falseChar());
    }

    /* ----------------------------------------------------------------------
     * 12.  Custom options – addition and removal via null value
     * ---------------------------------------------------------------------- */
    @Test
    public void customOptionsAddAndRemoveBehaviour() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .addCustomOption("key1", "value1")
                .addCustomOption("key2", 123);

        ReadOptions opts = builder.build();
        assertEquals("value1", opts.getCustomOption("key1"));
        assertEquals(123, opts.getCustomOption("key2"));

        // remove by passing null
        builder.addCustomOption("key1", null);
        opts = builder.build();
        assertNull(opts.getCustomOption("key1"));
        assertEquals(123, opts.getCustomOption("key2"));
    }

    /* ----------------------------------------------------------------------
     * 13.  Miscellaneous builder flags
     * ---------------------------------------------------------------------- */
    @Test
    public void builderFlagsAreHonoured() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .allowNanAndInfinity(true)
                .failOnUnknownType(false)
                .closeStream(false)
                .maxDepth(42)
                .lruSize(256)
                .returnAsJsonObjects()
                .floatPointBigDecimal()
                .integerTypeBigInteger();

        ReadOptions opts = builder.build();

        assertTrue(opts.isAllowNanAndInfinity());
        assertFalse(opts.isFailOnUnknownType());
        assertFalse(opts.isCloseStream());
        assertEquals(42, opts.getMaxDepth());
        assertEquals(256, opts.getLruSize());
        assertTrue(opts.isReturningJsonObjects());
        assertFalse(opts.isReturningJavaObjects());
        assertTrue(opts.isFloatingPointBigDecimal());
        assertFalse(opts.isFloatingPointDouble());
        assertTrue(opts.isIntegerTypeBigInteger());
        assertFalse(opts.isIntegerTypeLong());
    }

    /* ----------------------------------------------------------------------
     * 14.  Verify that build() clears caches and makes collections immutable
     * ---------------------------------------------------------------------- */
    @Test
    public void buildClearsCachesAndFreezesCollections() {
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        ReadOptions opts = builder.build();

        // caches should be empty after build
        assertTrue(((ReadOptionsBuilder.DefaultReadOptions) opts).injectorsCache.isEmpty());

        // attempt to modify a collection that should be immutable
        try {
            ((ReadOptionsBuilder.DefaultReadOptions) opts).fieldFilters.add(new StaticFieldFilter());
            fail("fieldFilters should be immutable after build");
        } catch (UnsupportedOperationException ignored) {}

        try {
            ((ReadOptionsBuilder.DefaultReadOptions) opts).injectorFactories.add(new MethodInjectorFactory());
            fail("injectorFactories should be immutable after build");
        } catch (UnsupportedOperationException ignored) {}
    }

    /* ----------------------------------------------------------------------
     * 15.  Verify that addPermanentClassFactory registers a factory globally
     * ---------------------------------------------------------------------- */
    @Test
    public void permanentClassFactoryIsVisibleInNewBuilders() {
        // Register a factory for java.util.ArrayList
        ReadOptionsBuilder.addPermanentClassFactory(ArrayList.class, new ArrayFactory<>(ArrayList.class));

        // New builder should have the factory already present
        ReadOptionsBuilder builder = new ReadOptionsBuilder();
        JsonReader.ClassFactory factory = builder.build().getClassFactory(ArrayList.class);
        assertNotNull(factory);
        assertTrue(factory instanceof ArrayFactory);
    }

    /* ----------------------------------------------------------------------
     * 16.  Verify that missing field handler can be set and retrieved
     * ---------------------------------------------------------------------- */
    @Test
    public void missingFieldHandlerIsStored() {
        DummyMissingHandler handler = new DummyMissingHandler();
        ReadOptionsBuilder builder = new ReadOptionsBuilder()
                .missingFieldHandler(handler);
        ReadOptions opts = builder.build();

        assertSame(handler, opts.getMissingFieldHandler());
    }
}
