package dev.ayushkr.configuration

import tools.jackson.databind.ObjectMapper
import tools.jackson.databind.json.JsonMapper
import tools.jackson.dataformat.yaml.YAMLMapper
import tools.jackson.module.kotlin.KotlinModule

/**
 * Provides the configured Jackson mappers used to read and write application data.
 *
 * The JSON mapper handles JSON documents, while the YAML mapper handles YAML configuration files.
 * Both mappers register Jackson's Kotlin module so Kotlin constructors and non-null properties are
 * interpreted correctly. This Kotlin object is the application's singleton configuration, so no
 * dependency injection container is needed to share the mappers. Each mapper is created once on
 * its first use and is then reused for the lifetime of the application.
 */
object JacksonConfiguration {
  /**
   * Reads and writes JSON documents using Kotlin-aware Jackson handling.
   *
   * Reuse this mapper for application data stored or exchanged as JSON.
   * It is initialized once, even when several callers request it at the same time.
   */
  val jsonMapper: ObjectMapper by lazy {
    JsonMapper.builder()
      .addModule(KotlinModule.Builder().build())
      .build()
  }

  /**
   * Reads and writes YAML documents using Kotlin-aware Jackson handling.
   *
   * Reuse this mapper for human-maintained configuration files written in YAML.
   * It is initialized once, even when several callers request it at the same time.
   */
  val yamlMapper: ObjectMapper by lazy {
    YAMLMapper.builder()
      .addModule(KotlinModule.Builder().build())
      .build()
  }
}
