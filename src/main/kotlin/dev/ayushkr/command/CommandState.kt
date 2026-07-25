package dev.ayushkr.command

/**
 * Represents the state of a command option for one parsed invocation.
 *
 * The state retains the option definition and the invocation arguments so callers can check
 * whether the option was supplied and, when applicable, obtain its value.
 * Instances are created from an [ActionState] rather than constructed directly by clients.
 */
class OptionState internal constructor(
  /** The option definition whose presence and value this state exposes. */
  val option: CommandOption,
  /** Arguments following the action token, used internally to resolve this option. */
  private val arguments: List<String>,
) {
  /**
   * Locates this option's first occurrence among the invocation arguments.
   *
   * The index is calculated whenever a state query needs it so callers always see the supplied
   * argument list. A negative result means the option was not provided for this invocation.
   */
  private val index: Int
    get() = arguments.indexOfFirst(option::matches)

  /** Whether this option occurs in the invocation arguments. */
  val exists: Boolean
    get() = index != -1

  /**
   * Converts this option's supplied value into the form needed by the caller.
   *
   * The [transform] receives the value immediately after the option token.
   * It runs only when the option was supplied; options without values fail while resolving it.
   * The converted value is returned, or `null` when the option was not supplied.
   * Invalid or missing required values result in an [IllegalArgumentException].
   */
  fun <T> value(transform: (String) -> T): T? =
    if (exists) transform(rawValue()) else null

  /**
   * Converts an option value that must be present for the command to continue.
   *
   * The [transform] receives the raw value immediately following the option token.
   * Use this for options required by a particular action, such as a destination path.
   * The converted value is returned when the option and its value are both present.
   * An [IllegalArgumentException] is thrown when the option is absent or lacks a value.
   */
  fun <T> requiredValue(transform: (String) -> T): T =
    value(transform)
      ?: throw IllegalArgumentException("Missing required option ${option.longToken}.")

  /**
   * Obtains the raw value that follows this option in the invocation arguments.
   *
   * Only options whose definition requires a value can use this helper.
   * A following token that starts with `-` is treated as another option rather than a value.
   * The raw value is returned for conversion by [value] or [requiredValue].
   * An [IllegalArgumentException] is thrown when the option has no valid value.
   */
  private fun rawValue(): String {
    check(option.requiresValue) { "Option ${option.longToken} does not have a value." }

    return arguments.getOrNull(index + 1)?.takeUnless { it.startsWith('-') }
      ?: throw IllegalArgumentException("Option ${option.longToken} requires a value.")
  }
}

/**
 * Represents the parsed action and arguments for one command invocation.
 *
 * It provides the entry point for querying options and positional arguments belonging to the
 * selected [action]. The action token itself is not included in [arguments].
 * Instances are created by [Array.getAction] after the invocation action has been validated.
 */
class ActionState internal constructor(
  /** The command action selected by the first invocation token. */
  val action: CommandAction,
  /** Arguments that follow [action] and are interpreted as options or positional values. */
  private val arguments: List<String>,
) {
  /**
   * Checks whether this invocation includes a given option.
   *
   * The [option] is resolved against the arguments held by this action state.
   * This is useful for optional flags whose presence changes command behavior.
   * The result is `true` when the option appears in the invocation and `false` otherwise.
   */
  fun hasOption(option: CommandOption): Boolean = option(option).exists

  /**
   * Creates state for querying one option within this invocation.
   *
   * The [option] identifies the supported flag or option to inspect.
   * The returned state can report whether it was supplied and read its value when applicable.
   * Creating the state does not require the option to be present in the arguments.
   */
  fun option(option: CommandOption): OptionState = OptionState(option, arguments)

  /**
   * Returns the first positional argument required by the selected command action.
   *
   * It skips known options and their values, then selects the first argument left for the command.
   * The [name] does not choose or change that argument; it gives the expected argument a readable
   * name, such as `name`, for the error message when it is missing.
   * The selected positional argument is returned unchanged.
   * An [IllegalArgumentException] is thrown when no positional argument is available.
   */
  fun requiredArgument(name: String): String =
    requiredArgument(index = 0, name = name)

  /**
   * Returns a positional argument at a required position for the selected command action.
   *
   * The [index] identifies the position after known options and their values have been skipped.
   * The [name] does not affect lookup; it gives the expected argument a readable name in errors.
   * The positional argument at the requested index is returned unchanged.
   * An [IllegalArgumentException] is thrown when the index is negative or no argument exists there.
   */
  fun requiredArgument(index: Int, name: String): String {
    require(index >= 0) { "Argument index must not be negative." }

    return positionalArguments().getOrNull(index)
      ?: throw IllegalArgumentException("Missing required argument <$name>.")
  }

  /**
   * Collects arguments that belong to the command rather than to a known option.
   *
   * Tokens without an option marker are retained as positional arguments.
   * Known options are skipped together with their required values, when applicable.
   * The returned list preserves the positional arguments' original order.
   * An [IllegalArgumentException] is thrown when an option marker names an unknown option.
   */
  private fun positionalArguments(): List<String> {
    val positionalArguments = mutableListOf<String>()
    var index = 0

    while (index < arguments.size) {
      val token = arguments[index]
      if (!token.startsWith('-')) {
        positionalArguments += token
        index++
        continue
      }

      val option = CommandOption.from(token)
      index += if (option.requiresValue) 2 else 1
    }

    return positionalArguments
  }
}
