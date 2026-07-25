package dev.ayushkr.configuration

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertSame

class JacksonConfigurationTest {
  @Test
  fun `mappers are shared singleton instances`() {
    assertSame(JacksonConfiguration.jsonMapper, JacksonConfiguration.jsonMapper)
    assertSame(JacksonConfiguration.yamlMapper, JacksonConfiguration.yamlMapper)
  }

  @Test
  fun `json mapper reads Kotlin data classes`() {
    val document = JacksonConfiguration.jsonMapper.readValue(
      """{"name":"hello-cli","enabled":true}""",
      CommandConfiguration::class.java,
    )

    assertEquals(CommandConfiguration(name = "hello-cli", enabled = true), document)
  }

  @Test
  fun `yaml mapper reads Kotlin data classes`() {
    val document = JacksonConfiguration.yamlMapper.readValue(
      """
      name: hello-cli
      enabled: true
      """.trimIndent(),
      CommandConfiguration::class.java,
    )

    assertEquals(CommandConfiguration(name = "hello-cli", enabled = true), document)
  }

  private data class CommandConfiguration(
    val name: String,
    val enabled: Boolean,
  )
}
