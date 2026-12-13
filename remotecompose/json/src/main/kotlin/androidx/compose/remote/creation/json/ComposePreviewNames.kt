package androidx.compose.remote.creation.json

/** The names the compose-preview profiles accept. */
internal object ComposePreviewNames {
  /** A name local to the document: an expression or comparison result. */
  val identifier = Regex("[A-Za-z_][A-Za-z0-9_]*")

  /**
   * A named value a host sets by name: an identifier or a dotted path, optionally qualified by a
   * domain (`HA:sun.sun.elevation`). The domain is the prefix `RemoteValue.Domain` writes, so the
   * whole string is the name on the wire and is never rewritten.
   */
  val stateName = Regex("(?:[A-Za-z_][A-Za-z0-9_]*:)?[A-Za-z_][A-Za-z0-9_]*(?:\\.[A-Za-z0-9_]+)*")

  /** A `@` reference to a [stateName]. */
  val stateReference = Regex("@${stateName.pattern}")
}
