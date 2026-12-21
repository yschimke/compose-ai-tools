# Remote Compose JSON compiler

`RemoteComposeJson.compile(source)` assembles authoring JSON into standard `.rc` bytes on a plain
JVM. Without `compilerProfile`, it uses AndroidX's unextended authoring parser. `dump(bytes)` is
operation-level inspection JSON, not an editable source round trip.

## Named integer expressions

Use the explicit top-level profile `compose-preview-integer-expressions-v1` when an integer state
value needs a computed expression, for example to select a StateLayout branch. This profile is an
extension provided by this compiler; it is not accepted by AndroidX's unextended JSON parser.
An unknown profile fails compilation. The profile name describes the source compiler, separately
from the Remote Compose API level and binary `profiles` feature mask in the document header.

```json
{
  "compilerProfile": "compose-preview-integer-expressions-v1",
  "header": { "width": 100, "height": 100 },
  "root": [
    { "type": "resources", "integers": { "page": { "value": 10, "export": true } } },
    {
      "type": "box",
      "modifiers": ["fillMaxSize"],
      "children": [
        { "type": "integerExpression", "name": "index", "value": "clamp(@page / 10 - 1, 0, 1)" },
        {
          "type": "stateLayout",
          "indexId": "@index",
          "children": [
            { "type": "box", "modifiers": ["fillMaxSize", { "background": "#FFFF0000" }] },
            { "type": "box", "modifiers": ["fillMaxSize", { "background": "#FF00FF00" }] }
          ]
        }
      ]
    }
  ]
}
```

Each `integerExpression` declares a document-wide integer name with a `value` expression. Names
use letters, digits and underscores, starting with a letter or underscore. References use `@name`
and must refer to previously declared integers. A reference may also name a state by its
[domain-qualified name](#domain-qualified-state-names). Forward references, duplicate names and float
references fail compilation. Expressions support signed 32-bit literals, parentheses, `+ - * / %`,
unary minus, `abs`, `min`, `max` and `clamp`, using AndroidX's integer expression compiler and normal
32-bit arithmetic. They are not promoted to floats. Division by zero and integer overflow retain
the runtime's arithmetic behavior; the compiler does not promise arbitrary-precision arithmetic.

A declaration must fit the wire operation's 32 operand/operator slots. Split larger expressions
into ordered named declarations. Declarations only accept `type`, `name` and `value`; they do not
draw a component or accept modifiers. Put expressions inside a layout-bearing Box before the
StateLayout or other content that reads them, so the player's normal paint path evaluates updates.
Inactive-branch evaluation and transitions follow the player's behavior.

The adapter registers a parser extension and emits ordinary `IntegerExpression` operations. It
does not replace AndroidX parser classes, convert integer state to floats, or patch binary bytes.
Its internal package placement allows access to the expression compiler and symbol tables exposed
with package visibility in AndroidX alpha18/19. Dependency upgrades must run the profile tests.
Player support remains a separate requirement: compiling successfully is not a rendering claim.

Run `./gradlew :remotecompose-json:test :remotecompose-json:checkKotlinAbi`.

## Independent text state

The explicit `compose-preview-state-v1` profile includes integer expressions and adds
`{"type":"mutableString","name":"label","value":"Ready"}`. Every declaration allocates a
distinct named string ID through AndroidX's `addNamedString` writer API. Two variables initialized
to the same text cannot alias each other or a text literal. Names are identifiers or
[domain-qualified names](#domain-qualified-state-names) and must not already be declared. Values must be non-null strings; only `type`,
`name` and `value` are accepted.

Use `@label` in text content and as the target of a `valueStringChange` action. The stock action
parser interprets values beginning with `@` or `$` as references. To assign such text literally,
declare an ordinary string variable containing it, then reference that immutable literal's ID.
String equality and StateLayout selection are not added by this profile.

The unextended parser and the existing integer-expression profile keep their behavior. In
particular, stock `variable` declarations of `vtype:string` still intern equal text; use the new
declaration when independent mutable identity is required. The profile emits ordinary
`NamedVariable` and `TextData` operations, with no binary rewriting or custom player opcode.

## Exact decimal comparisons

The state profile also accepts `{"type":"floatEquals","name":"match","left":"@page","right":1.25}`.
Each operand is a finite Float literal or a previously declared scalar Float reference, by
identifier or [domain-qualified name](#domain-qualified-state-names); integer,
text, collection, forward and expression-string operands are rejected. The output is an integer
0/1 usable by subsequent `integerExpression` declarations and StateLayout index calculations.
Only `type`, `name`, `left` and `right` are accepted, and output names must be unique identifiers.

The compiler emits creation-compose's exact Float equality sequence followed by an integer
expression reading its result. It does not use an epsilon or approximate equality, so adjacent
finite Floats remain distinct. Literal values use Float precision. The player must publish the
integer view of Float results as AndroidX does; older CMP player builds need rc-players#94.
Host-supplied non-finite values are outside this finite-selector contract.

## Colours tweened by state

The state profile also accepts
`{"type":"colorTween","name":"track","from":"@colors.outline","to":"@colors.primary","fraction":"@checked"}`.
It declares a colour usable as `@colors.track` wherever a colour is read: text `color`, a paint
`color`, a `background` modifier. `from` and `to` are `@colors` references, typically named theme
colours such as `USER:WearM3.primary`. `fraction` is a number in 0..1, a scalar Float reference, or
an integer reference holding 0 or 1, the shape a boolean state is declared in. Names follow
[domain-qualified names](#domain-qualified-state-names) and must not repeat a colour. Only `type`,
`name`, `from`, `to` and `fraction` are accepted.

The compiler emits a standard `ColorExpression` tween, as creation-compose's `RemoteColor` tween
does. An integer fraction is first converted by `ifElse(1, 0, value)`, the expression
`RemoteBoolean` writes. So a Wear Remote Material 3 selection colour, such as a `RemoteSwitchButton`
track bound to `HA:light.kitchen.is_on`, compiles to the same operations the component captures as.

## Every `graphicsLayer` attribute

AndroidX's parser maps six `graphicsLayer` keys (`scaleX`, `scaleY`, `rotationZ`, `translationX`,
`translationY`, `alpha`) and silently drops any other, so a door rotated about its top edge with
`rotationX` compiled unrotated. The state profile maps every float attribute
`GraphicsLayerModifierOperation` carries: those six plus `rotationX`, `rotationY`,
`transformOriginX`, `transformOriginY`, `translationZ`, `shadowElevation` and `cameraDistance`.
Each value is anything the parser reads as a float — a number, a `@` reference or an infix
expression — and a key outside that list is refused by name rather than dropped.

## Images

`resources.bitmaps` inlines a picture (`{"base64": …}` or a `data:` URL) into the document, but the
authoring dialect had no way to then draw one by name. The state profile adds
`{"type":"image","bitmap":"@bitmaps.door","contentScale":"crop","modifiers":[…]}`: a canvas the size
of the component that draws the whole bitmap scaled into it, as creation-compose's `RemoteImage`
lowers. `contentScale` takes Compose's names (`fit`, the default, `crop`, `fillBounds`, `inside`,
`fillWidth`, `fillHeight`, `none`); `contentDescription` is optional. An unknown bitmap, a bare name
or an unknown scale is a located refusal.

Since `remote-creation-core` 1.0.0-alpha26 AndroidX's parser stores only PNG and refuses anything
else ("only PNG is supported, and this is a JPEG"). `compile` therefore re-encodes any inline bitmap
that is not a PNG but that `javax.imageio` decodes — JPEG, GIF, BMP — as a PNG of the same pixels
before the parser reads it, in every profile, including unprofiled documents. A PNG is inlined byte
for byte, and a document whose bitmaps are all PNG reaches the parser as the exact text given. A
payload that decodes from base64 but is no image the JVM reads is refused with a message naming the
bitmap. EXIF orientation is not applied: a photo draws as its pixels are stored. `file` references
are still read by the parser itself, so they must be PNG.

## Domain-qualified state names

A host sets named state by its wire name, and Remote Compose writes a `RemoteValue.Domain` as a
prefix: `RemoteValue.Domain("HA")` names `sun.sun.elevation` as `HA:sun.sun.elevation`. The state
profiles accept that name verbatim wherever named state is declared or read: a `mutableString`
name, an `@` reference in `integerExpression`, and a `floatEquals` operand. The grammar is an
optional identifier domain and `:`, then an identifier followed by any number of `.segment`s of
letters, digits and underscores (`card.title`, `HA:light.s0.state_int`). Names these profiles
declare as results (`integerExpression` and `floatEquals` names) stay identifiers.

AndroidX's own expression tokenizer ends a name at `:`, so the integer profile passes it a
temporary local alias of the same ID. The program it emits holds IDs, not names, so the document is
the one an identifier would produce, and the alias is not visible to later declarations. Stock
parser fields outside these profiles, such as `valueIntegerExpressionChange` expressions, still need
an identifier: declare an `integerExpression` reading the qualified name and use that.
