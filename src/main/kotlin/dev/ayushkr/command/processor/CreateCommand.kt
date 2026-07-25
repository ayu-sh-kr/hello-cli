package dev.ayushkr.command.processor

import dev.ayushkr.command.ActionState
import dev.ayushkr.command.CommandOption
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardOpenOption.CREATE
import java.nio.file.StandardOpenOption.TRUNCATE_EXISTING
import org.slf4j.LoggerFactory

/**
 * Executes the `create` action selected from a parsed invocation.
 *
 * It reads the item's required name and destination path from the supplied action state.
 * The override flag determines whether an existing file may be replaced by the create operation.
 * Execution creates an empty file at the resolved location.
 */
class CreateCommand(
  /** Holds the parsed arguments and options used to prepare this create request. */
  state: ActionState,
) : Command(state) {
  /** Records create operation progress and resolved file locations. */
  private val log = LoggerFactory.getLogger(javaClass)

  /** Names the item that the command should create. */
  private val name: String = state.requiredArgument("name")
  /** Identifies the directory where the new file should be created. */
  private val directory: Path = state.option(CommandOption.PATH).requiredValue(Path::of)
  /** Indicates whether creation may replace an item that already exists. */
  private val overwriteExisting: Boolean = state.hasOption(CommandOption.OVERRIDE)

  /**
   * Performs the prepared create action.
   *
   * The command resolves the file location from the requested name and directory.
   * Without `--override`, it fails when a file already exists at that location.
   * With `--override`, it creates the file when absent or empties the existing file.
   * The function returns after the file has been created or replaced.
   * Filesystem failures are reported by the underlying file API.
   */
  override fun run() {
    val file = directory.resolve(name)
    log.info("Creating file {} (override: {}).", file, overwriteExisting)

    if (overwriteExisting) {
      Files.newOutputStream(file, CREATE, TRUNCATE_EXISTING).use { }
    } else {
      Files.createFile(file)
    }

    log.info("Created file {}.", file)
  }
}
