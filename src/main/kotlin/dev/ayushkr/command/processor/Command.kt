package dev.ayushkr.command.processor

import dev.ayushkr.command.ActionState
import org.slf4j.LoggerFactory

/**
 * Defines the executable unit selected from a parsed command-line action.
 *
 * A command receives the validated [state] for its action and may use it to obtain arguments
 * and options during construction. Concrete commands encapsulate the work for one action while
 * keeping action parsing outside of their execution logic. Call [run] after a command has been
 * resolved by [CommandRunner]. Implementations may report invalid input through an exception.
 */
sealed class Command(
  /**
   * Holds the parsed action, options, and arguments used by this command.
   *
   * Subclasses read this state while preparing or executing their action-specific work.
   */
  protected val state: ActionState,
) {
  /** Records command preparation events for diagnostics. */
  private val log = LoggerFactory.getLogger(javaClass)

  init {
    log.debug("Prepared {} command.", state.action)
  }

  /**
   * Executes the work represented by this command.
   *
   * Implementations use the state supplied at construction to perform their action.
   * Output and other observable effects are determined by the concrete command.
   * Invalid required input can cause an [IllegalArgumentException] before or during execution.
   * The function returns when the command has finished its work.
   */
  abstract fun run()
}
