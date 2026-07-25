package dev.ayushkr.command

/**
 * Checks whether these command-line arguments begin with the requested [action].
 *
 * The first array element is treated as the action token; remaining elements are ignored.
 * Matching uses the action's accepted token set and is therefore case-sensitive at this stage.
 * An empty argument array returns `false`.
 * This function does not validate or parse the rest of the invocation.
 */
fun Array<String>.hasAction(action: CommandAction): Boolean =
  firstOrNull()?.let(action::matches) == true

/**
 * Checks whether these command-line arguments begin with any supported action.
 *
 * The first array element is looked up as an action token, with case normalized by the lookup.
 * An empty array or an unknown first token returns `false`.
 * Remaining arguments are not inspected and can contain any values.
 * Use this as a lightweight guard before resolving the invocation with [getAction].
 */
fun Array<String>.hasAction(): Boolean =
  firstOrNull()?.let(CommandAction::fromOrNull) != null

/**
 * Resolves these command-line arguments into an [ActionState].
 *
 * The first array element is parsed as a [CommandAction], and every following element is stored
 * as that action's arguments. The returned state can then expose options and positional values
 * to the selected command. An empty array throws [IllegalArgumentException] because no action
 * was supplied. An unknown first token also throws [IllegalArgumentException].
 */
fun Array<String>.getAction(): ActionState {
  val actionToken = firstOrNull()
    ?: throw IllegalArgumentException("No command action provided.")
  val action = CommandAction.from(actionToken)

  return ActionState(action, drop(1))
}
