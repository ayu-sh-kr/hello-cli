package dev.ayushkr.command.processor

import dev.ayushkr.command.ActionState
import dev.ayushkr.command.CommandOption
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import org.slf4j.LoggerFactory

/**
 * Executes the `rename` action selected from a parsed invocation.
 *
 * It reads the current and replacement file names from positional command arguments.
 * Both file locations are resolved inside the directory supplied through the path option.
 * The override flag controls whether a file already using the replacement name may be replaced.
 */
class RenameCommand(
  /** Holds the parsed arguments and options used to prepare this rename request. */
  state: ActionState,
) : Command(state) {
  /** Records rename operation progress and resolved file locations. */
  private val log = LoggerFactory.getLogger(javaClass)

  /** Names the existing file that should be renamed. */
  private val currentName: String = state.requiredArgument(index = 0, name = "current-name")
  /** Names the file after the rename has completed. */
  private val replacementName: String = state.requiredArgument(index = 1, name = "new-name")
  /** Identifies the directory containing the file to rename. */
  private val directory: Path = state.option(CommandOption.PATH).requiredValue(Path::of)
  /** Indicates whether an existing replacement file may be replaced. */
  private val overwriteExisting: Boolean = state.hasOption(CommandOption.OVERRIDE)

  /**
   * Renames the requested file within its configured directory.
   *
   * The source and destination are resolved from the parsed file names and directory.
   * Without `--override`, the operation fails when the replacement file already exists.
   * With `--override`, an existing replacement file is replaced during the move.
   * The function returns after the filesystem has completed the rename.
   * Filesystem failures are reported by the underlying file API.
   */
  override fun run() {
    val source = directory.resolve(currentName)
    val destination = directory.resolve(replacementName)
    log.info("Renaming file {} to {} (override: {}).", source, destination, overwriteExisting)

    if (overwriteExisting) {
      Files.move(source, destination, REPLACE_EXISTING)
    } else {
      Files.move(source, destination)
    }

    log.info("Renamed file {} to {}.", source, destination)
  }
}
