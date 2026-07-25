package dev.ayushkr.command.processor

import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import org.junit.jupiter.api.io.TempDir

class CommandRunnerTest {
  @TempDir
  lateinit var directory: Path

  @Test
  fun `create makes an empty file in the requested directory`() {
    CommandRunner.commandFor(arrayOf("create", "draft.txt", "--path", directory.toString())).run()

    val file = directory.resolve("draft.txt")
    assertTrue(Files.isRegularFile(file))
    assertTrue(Files.size(file) == 0L)
  }

  @Test
  fun `rename changes a file name in the requested directory`() {
    val source = directory.resolve("draft.txt")
    Files.writeString(source, "contents")

    CommandRunner.commandFor(
      arrayOf("rename", "draft.txt", "published.txt", "--path", directory.toString()),
    ).run()

    val destination = directory.resolve("published.txt")
    assertFalse(Files.exists(source))
    assertTrue(Files.isRegularFile(destination))
    assertTrue(Files.readString(destination) == "contents")
  }

  @Test
  fun `delete removes a file from the requested directory`() {
    val file = directory.resolve("obsolete.txt")
    Files.createFile(file)

    CommandRunner.commandFor(arrayOf("delete", "obsolete.txt", "--path", directory.toString())).run()

    assertFalse(Files.exists(file))
  }
}
