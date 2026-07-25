package dev.ayushkr.command

/**
 * Describes a command-line item that the parser can recognize.
 *
 * Each item supplies every spelling that can identify it, such as a command action or an option.
 * The parser uses those spellings to turn raw invocation tokens into command state.
 * Implementations keep token matching consistent across the command layer.
 */
sealed interface CommandElement {
  /**
   * Contains every command-line spelling accepted for this item.
   *
   * The parser compares incoming tokens against this set when resolving actions and options.
   */
  val tokens: Set<String>

  /**
   * Determines whether an incoming command-line token identifies this item.
   *
   * The supplied [token] is compared with the accepted [tokens] without changing it.
   * This lets each caller decide whether case normalization is appropriate before matching.
   * The result is `true` only when the token is an accepted spelling for this item.
   */
  fun matches(token: String): Boolean = token in tokens
}

/**
 * Enumerates the actions accepted as the first token of a command invocation.
 *
 * Each action maps to one canonical command token and implements [CommandElement] so it can be
 * matched consistently by the command parser. Use [fromOrNull] for optional lookup and [from]
 * when an unknown action should be reported as an error.
 */
enum class CommandAction(private val token: String) : CommandElement {
  /** Creates an empty file in the supplied directory. */
  CREATE("create"),
  /** Renames a file in the supplied directory. */
  RENAME("rename"),
  /** Deletes a file from the supplied directory. */
  DELETE("delete");

  /** The single canonical token that selects this action. */
  override val tokens: Set<String> = setOf(token)

  companion object {
    /**
     * Finds the action represented by a command-line token when one is available.
     *
     * The [token] is normalized to lowercase so action names can be written in any case.
     * Unknown tokens do not cause an error because this lookup is intended for optional checks.
     * The matching action is returned, or `null` when the token names no supported action.
     */
    fun fromOrNull(token: String): CommandAction? =
      entries.firstOrNull { it.matches(token.lowercase()) }

    /**
     * Resolves a command-line token to a supported action.
     *
     * The [token] is looked up using the same case-insensitive rules as [fromOrNull].
     * Use this when an action is required for the invocation to be valid.
     * The matching action is returned.
     * An [IllegalArgumentException] is thrown when the token is not a known action.
     */
    fun from(token: String): CommandAction =
      fromOrNull(token)
        ?: throw IllegalArgumentException("Unknown command action: $token")
  }
}

/**
 * Enumerates options and flags that commands may accept.
 *
 * Each option exposes long and short tokens for parsing, together with whether a separate value
 * must follow the option token. The parser uses this metadata to identify options and consume
 * the correct number of invocation arguments.
 */
enum class CommandOption(
  /** The canonical long-form token, such as `--path`. */
  val longToken: String,
  /** The abbreviated token, such as `-p`. */
  val shortToken: String,
  /** Whether this option must be followed by a non-option value. */
  val requiresValue: Boolean,
) : CommandElement {
  /** Supplies the path used by the selected command. */
  PATH("--path", "-p", requiresValue = true),
  /** Allows the selected command to replace an existing item. */
  OVERRIDE("--override", "-o", requiresValue = false);

  /** All accepted spellings of this option. */
  override val tokens: Set<String> = setOf(longToken, shortToken)

  companion object {
    /**
     * Resolves a command-line token to one of the supported options.
     *
     * The [token] must exactly match either the long or short spelling exposed by an option.
     * Use this while parsing arguments that begin with an option marker.
     * The matching option is returned so the parser can decide whether to consume a value.
     * An [IllegalArgumentException] is thrown for an unknown option token.
     */
    fun from(token: String): CommandOption =
      entries.firstOrNull { it.matches(token) }
        ?: throw IllegalArgumentException("Unknown command option: $token")
  }
}
