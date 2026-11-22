# Table 1. Survival by event

| Index | Date | Subject | Dev | KTester | Ouédraogo |
|---:|---|---|---:|---:|---:|
| 0 | 2024-10-13 | t = 4.30.0 | 1015 (100.0%) | 2105 (100.0%) | 1114 (100.0%) |
| 1 | 2024-10-17 | - Updated to use ClassUtilities.classLoader(clazz.class) to be to choose the json-io module class loader. | 1015 (100.0%) | 2100 (99.8%) | 1113 (99.9%) |
| 2 | 2024-10-17 | Simplifying array processing in json-io | 912 (89.9%) | 2064 (98.1%) | 1058 (95.0%) |
| 3 | 2024-10-25 | JsonParser - resolving [] after close array ] is processed. Working toward eliminating 2nd pass through graph. | 912 (89.9%) | 2063 (98.0%) | 1058 (95.0%) |
| 5 | 2024-10-26 | Moving closer to complete resolution of Java objects during parsing | 912 (89.9%) | 1972 (93.7%) | 1035 (92.9%) |
| 8 | 2024-11-08 | - @id can be any Number type | 912 (89.9%) | 1962 (93.2%) | 1035 (92.9%) |
| 9 | 2024-11-10 | @items, @keys, and @enum are no longer placed into the jsonStore - these are explicit fields on JsonObject now. | 905 (89.2%) | 1919 (91.2%) | 1015 (91.1%) |
| 10 | 2024-11-11 | JsonObject improvements | 895 (88.2%) | 1876 (89.1%) | 1015 (91.1%) |
| 12 | 2024-11-17 | simple clean ups | 895 (88.2%) | 1866 (88.6%) | 1014 (91.0%) |
| 22 | 2024-11-24 | - Write complex enums without the annonymous class name, but find the appropriate parent enough, because the annonymous class name .getClass().isEnum() is false. | 895 (88.2%) | 1850 (87.9%) | 1014 (91.0%) |
| 23 | 2024-11-24 | Removed Optional from getClassIfEnum() | 862 (84.9%) | 1848 (87.8%) | 1006 (90.3%) |
| 24 | 2024-11-24 | Removed Optional, not a fan of it. | 862 (84.9%) | 1848 (87.8%) | 992 (89.0%) |
| 39 | 2025-01-14 | Simplified factory classes. | 807 (79.5%) | 1700 (80.8%) | 938 (84.2%) |
| 46 | 2025-01-21 |   * New custom `ClassFactory` classes are easier to write:     * See [examples](user-guide.md#classfactory-and-customwriter-examples)   * `ByteBuffer` and `CharBuffer` now natively supported.   * `CompactMap` supported added via `CompactMapFactory` and `CompactMapWriter`.   * `Sealable*` tests moved from `java-util` to `json-io` (and so have the `Sealable*` classes). | 804 (79.2%) | 1700 (80.8%) | 938 (84.2%) |
| 47 | 2025-02-01 | Time and Date classes compressed down to single String field | 737 (72.6%) | 1697 (80.6%) | 927 (83.2%) |
| 48 | 2025-02-03 | - All older Java date-time and newer temporal classes output in single String in Map format - Formatters default to more industry standard formats - Many new test cases added | 724 (71.3%) | 1671 (79.4%) | 843 (75.7%) |
| 50 | 2025-02-08 | Uniformizing Writers ahead of making them data-driven (config-driven) | 724 (71.3%) | 1670 (79.3%) | 843 (75.7%) |
| 55 | 2025-02-11 | Replaced hintType (Class) with fullType (Type) in JsonValue. Now the full Generic information is kept | 724 (71.3%) | 1637 (77.8%) | 812 (72.9%) |
| 63 | 2025-02-16 | Down to 10 calls to jsonObj.getJavaType left.  Still a few places Type not being set | 724 (71.3%) | 1636 (77.7%) | 812 (72.9%) |
| 65 | 2025-02-16 | - TypeUtilities added. - Down to 4 main uses of jsonValue.getJavaType() - need to eliminate those 4 then we can remove the javaType field. | 724 (71.3%) | 1633 (77.6%) | 812 (72.9%) |
| 66 | 2025-02-16 | 2 failing tests related to CompactMap - It is not locating the CustomReader for it. | 722 (71.1%) | 1582 (75.2%) | 812 (72.9%) |
| 79 | 2025-02-24 | #### 4.50 Major Improvements to Type Resolution and API Usability * **Enhanced Type System Support**   * `json-io` now leverages `java-util`'s sophisticated `TypeUtilities` framework to provide comprehensive resolution of complex Java generics:       * Full support for `ParameterizedTypes` (e.g., `Map<String, List<Person>>`)       * Proper handling of `GenericArrayTypes` for arrays with generic components       * Resolution of `TypeVariables` in generic class hierarchies       * Support for `WildcardTypes` (`? extends`, `? super`) in generic declarations       * These improvements enable more accurate field type inferencing during Java object resolution, particularly for complex nested generic structures. * **New Type-Aware API Capabilities**   * Added advanced type specification via the new `TypeHolder` class:       * Enables capturing and preserving full generic type information at runtime       * Allows specifying complex parameterized types as deserialization targets       * Example: `new TypeHolder<Map<String, List<Person>>>() {}`   * The `JsonIo` class now accepts `TypeHolder` instances, allowing precise type targeting beyond what's possible with raw `Class` references alone. * **Fluent Builder API for Improved Developer Experience**   * Introduced a new fluent builder pattern through the `JsonIo.toJava()` API family:       * More intuitive, chainable API that clearly separates the input source from the target type       * Provides dedicated methods for different input types (String, InputStream, JsonObject)       * Offers type-specific terminal operations:           * `asClass(Class<T>)` for simple class-based conversion           * `asType(TypeHolder<T>)` for generic type conversion       * Examples:         ```java         // Simple class conversion         Person person = JsonIo.toJava(jsonString, options).asClass(Person.class); | 722 (71.1%) | 1582 (75.2%) | 775 (69.6%) |
| 88 | 2025-02-28 | More robust field injector and access | 722 (71.1%) | 1582 (75.2%) | 771 (69.2%) |
| 96 | 2025-03-06 | - updated to 4.50.0 - consuming java-util 3.1.1 | 721 (71.0%) | 1557 (74.0%) | 771 (69.2%) |
| 98 | 2025-03-09 | - Improved CompactMap and CompactSet JSON format. - Added many new tests. | 719 (70.8%) | 1557 (74.0%) | 771 (69.2%) |
| 102 | 2025-03-24 | - removed unused ClassFactories. - added ability to specify notCustmoRead/Written classes in notCustomRead.txt and notCustomWritten.txt | 711 (70.0%) | 1533 (72.8%) | 771 (69.2%) |
| 118 | 2025-06-18 | Merge pull request #316 from jdereg/codex/check-if-gettype/settype-called-during-parsing | 435 (42.9%) | 1531 (72.7%) | 771 (69.2%) |
| 142 | 2025-06-18 | Merge pull request #339 from jdereg/codex/fix-test-failure-for-getuniquefieldname | 434 (42.8%) | 1531 (72.7%) | 771 (69.2%) |
| 181 | 2025-06-19 | Merge pull request #377 from jdereg/codex/fix-testwriteenumsasstring-failure | 434 (42.8%) | 1530 (72.7%) | 771 (69.2%) |
| 186 | 2025-06-19 | fixesfixes | 434 (42.8%) | 1526 (72.5%) | 771 (69.2%) |
| 231 | 2025-06-21 | using new java-util 3.5.0 | 434 (42.8%) | 1517 (72.1%) | 771 (69.2%) |
| 235 | 2025-06-22 | Generalized the convertArgs to work with both Methods or Constructors (Executale's) | 434 (42.8%) | 1511 (71.8%) | 771 (69.2%) |
| 267 | 2025-06-26 | Optimize putAll() with bulk operations and hash invalidation optimization | 434 (42.8%) | 1510 (71.7%) | 771 (69.2%) |
| 280 | 2025-06-26 | Optimize ObjectResolver.traverseCollection() with early null exits and reduced getClass() calls | 434 (42.8%) | 1509 (71.7%) | 771 (69.2%) |
| 286 | 2025-06-28 | minor changes | 434 (42.8%) | 1506 (71.5%) | 771 (69.2%) |
| 287 | 2025-06-28 | Fix critical security vulnerabilities in type casting and validation | 434 (42.8%) | 1504 (71.4%) | 764 (68.6%) |
| 289 | 2025-06-29 | Security: Add permanent security limits for ReadOptions | 434 (42.8%) | 1479 (70.3%) | 729 (65.4%) |
| 290 | 2025-06-29 | added configuration for all security settings, removed hard-coded constants, all readOption/writeOptions have their global "addPermanent" versions. | 434 (42.8%) | 1460 (69.4%) | 727 (65.3%) |
| 292 | 2025-06-30 | Enhancement: Add automatic DTO support via enhanced Converter integration | 434 (42.8%) | 1454 (69.1%) | 727 (65.3%) |
| 300 | 2025-07-14 | Updated for 4.57.0 | 434 (42.8%) | 1454 (69.1%) | 727 (65.3%) |
