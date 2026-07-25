package dev.ayushkr

import dev.ayushkr.command.processor.CommandRunner

fun main(args: Array<String>) {
  CommandRunner.commandFor(args)
    .run()
}
