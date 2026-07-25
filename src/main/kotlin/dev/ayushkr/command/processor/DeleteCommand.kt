package dev.ayushkr.command.processor

import dev.ayushkr.command.ActionState
import dev.ayushkr.command.CommandOption
import java.nio.file.Files
import java.nio.file.Path
import org.slf4j.LoggerFactory

/**
 * Executes the `delete` action selected from a parsed invocation.
 *
 * It reads the required file name and resolves it inside the directory supplied through the path
 * option. The action removes only that resolved file and does not recursively delete directories.
 * A missing file or a directory that cannot be deleted is reported by the filesystem.
 */
class DeleteCommand(
  /** Holds the parsed arguments and options used to prepare this delete request. */
  state: ActionState,
) : Command(state) {
  /** Records delete operation progress and resolved file locations. */
  private val log = LoggerFactory.getLogger(javaClass)

  /** Names the file that should be removed. */
  private val name: String = state.requiredArgument("name")
  /** Identifies the directory containing the file to remove. */
  private val directory: Path = state.option(CommandOption.PATH).requiredValue(Path::of)

  /**
   * Deletes the requested file from its configured directory.
   *
   * The command resolves the file location from the parsed name and directory.
   * It uses non-recursive deletion, so non-empty directories cannot be removed accidentally.
   * The function returns after the file has been removed.
   * Filesystem failures, including a missing file, are reported by the underlying file API.
   */
  override fun run() {
    val file = directory.resolve(name)
    log.info("Deleting file {}.", file)
    Files.delete(file)
    log.info("Deleted file {}.", file)
  }
}
