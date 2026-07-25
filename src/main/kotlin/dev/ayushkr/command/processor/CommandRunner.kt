package dev.ayushkr.command.processor

import dev.ayushkr.command.CommandAction
import dev.ayushkr.command.getAction
import org.slf4j.LoggerFactory

/**
 * Builds executable commands from complete command-line invocations.
 *
 * The runner parses the action token and selects the command class responsible for that action.
 * It does not run the command, leaving execution and output control to its caller.
 * This keeps action parsing and command dispatch in one place.
 */
object CommandRunner {
  /** Records command parsing and dispatch events for diagnostics. */
  private val log = LoggerFactory.getLogger(CommandRunner::class.java)

  /**
   * Creates the command selected by a command-line argument array.
   *
   * The [args] array must begin with a supported action token followed by its arguments.
   * It is parsed into action state before the corresponding concrete command is constructed.
   * The selected command is returned without being executed.
   * An [IllegalArgumentException] is thrown when the action token is absent or unknown.
   */
  fun commandFor(args: Array<String>): Command {
    val state = args.getAction()

    val command = when (state.action) {
      CommandAction.CREATE -> CreateCommand(state)
      CommandAction.RENAME -> RenameCommand(state)
      CommandAction.DELETE -> DeleteCommand(state)
    }

    log.info("Dispatched {} action to {}.", state.action, command::class.simpleName)
    return command
  }
}
