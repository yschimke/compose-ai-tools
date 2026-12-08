@file:Suppress("RestrictedApiAndroidX", "INVISIBLE_REFERENCE", "INVISIBLE_MEMBER")

package ee.schimke.composeai.wear.preview

import android.content.Context
import androidx.compose.remote.creation.compose.layout.RemoteBox
import androidx.compose.remote.creation.compose.layout.RemoteCanvas
import androidx.compose.remote.creation.compose.layout.RemoteComposable
import androidx.compose.remote.creation.compose.modifier.RemoteModifier
import androidx.compose.remote.creation.compose.modifier.background
import androidx.compose.remote.creation.compose.modifier.clip
import androidx.compose.remote.creation.compose.modifier.fillMaxSize
import androidx.compose.remote.creation.compose.modifier.padding
import androidx.compose.remote.creation.compose.shapes.RemoteRoundedCornerShape
import androidx.compose.remote.creation.compose.state.RemoteColor
import androidx.compose.remote.creation.compose.state.RemoteFloat
import androidx.compose.remote.creation.compose.state.RemotePaint
import androidx.compose.remote.creation.compose.state.RemoteValue
import androidx.compose.remote.creation.compose.state.asRemoteDp
import androidx.compose.remote.creation.compose.state.rc
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.glance.wear.WearWidgetBrush
import androidx.glance.wear.WearWidgetData
import androidx.glance.wear.WearWidgetDocument
import androidx.glance.wear.color
import androidx.glance.wear.core.WearWidgetParams
import androidx.glance.wear.core.WearWidgetRawContent
import androidx.glance.wear.isEmpty

/**
 * Upstream's `WearWidgetDocument`, with the host frame left to the device.
 *
 * Upstream's container (`androidx.glance.wear.composable.WearWidgetContainer`) writes the host's
 * padding and corner radius into the document as constants at capture time, so a document captured
 * for one host shape — a squircle's 8dp insets and 26dp corners — keeps them when it plays in
 * another, such as a round host's 35dp/16dp stadium. This one declares them as the named floats in
 * [HostFrame] instead, each defaulting to the [params] it was captured with, so a device that plays
 * the document can write in its own host's values (`hardcodeNamedValues` in `rc-player-edit`, then
 * `adaptTo` to fold them into the literals a widget player reads) and one capture fits every host.
 * Played as it is, it draws exactly what upstream's capture would.
 *
 * Everything else is upstream's: the background brush chain drawn into the rounded rect (default
 * `surfaceContainerLow` when [background] is empty), the content inset by the padding, and the
 * capture itself — upstream's `WearWidgetDocument`, with a frame of zero padding and corners.
 */
class HostFramedWearWidgetDocument(
  private val background: WearWidgetBrush,
  private val content: @RemoteComposable @Composable () -> Unit,
) : WearWidgetData {

  /**
   * Upstream's own capture, for the canvas, profile and extras of whichever Glance Wear is
   * installed (its profile API differs between alphas), but with no frame of its own: a transparent
   * fill and no padding or corners, so the named container inside is the widget's.
   */
  override suspend fun captureRawContent(
    context: Context,
    params: WearWidgetParams,
    isInspectionMode: Boolean,
  ): WearWidgetRawContent =
    WearWidgetDocument(UNFRAMED_BACKGROUND) {
        HostFramedWearWidgetContainer(params, background, content)
      }
      .captureRawContent(context, params.withoutFrame(), isInspectionMode)

  /**
   * The host frame values a [HostFramedWearWidgetDocument] declares, in dp, each a `USER` float
   * named [valueName] (`USER:<valueName>` in the document). The names are the ones
   * homeassistant-remotecompose's `WearWidgetTemplate` writes a watch's `WearWidgetParams` into, so
   * its `instantiate` plays a document exported with this one unchanged.
   */
  enum class HostFrame(val valueName: String) {
    HorizontalPadding("wear.container.horizontal_padding"),
    VerticalPadding("wear.container.vertical_padding"),
    CornerRadius("wear.container.corner_radius");

    /** This value in [params]: what a device writes in for its own host. */
    fun of(params: WearWidgetParams): Float =
      when (this) {
        HorizontalPadding -> params.horizontalPaddingDp
        VerticalPadding -> params.verticalPaddingDp
        CornerRadius -> params.cornerRadiusDp
      }

    companion object {
      /** Every host frame value of [params], by name: the map a device hardcodes. */
      fun valuesOf(params: WearWidgetParams): Map<String, Float> = entries.associate {
        it.valueName to it.of(params)
      }
    }
  }

  private companion object {
    /** A fill that draws nothing, so upstream's container adds no background of its own. */
    val UNFRAMED_BACKGROUND: WearWidgetBrush = WearWidgetBrush.color(Color.Transparent.rc)
  }
}

/** [this] with no host frame: what upstream's container is captured with around the named one. */
private fun WearWidgetParams.withoutFrame(): WearWidgetParams =
  WearWidgetParams(
    instanceId = instanceId,
    containerType = containerType,
    widthDp = widthDp,
    heightDp = heightDp,
    horizontalPaddingDp = 0f,
    verticalPaddingDp = 0f,
    cornerRadiusDp = 0f,
    rendererVersion = rendererVersion,
  )

// Forked from androidx.wear.compose.material3.ColorScheme.surfaceContainerLow, as upstream does.
private val surfaceContainerLowColor: RemoteColor = Color(red = 39, green = 36, blue = 48).rc

/** Upstream's `WearWidgetContainer`, its padding and corner radius the named [HostFrame] values. */
@RemoteComposable
@Composable
private fun HostFramedWearWidgetContainer(
  params: WearWidgetParams,
  background: WearWidgetBrush,
  content: @RemoteComposable @Composable () -> Unit,
) {
  fun named(frame: HostFramedWearWidgetDocument.HostFrame): RemoteFloat =
    RemoteFloat.createNamedRemoteFloat(frame.valueName, frame.of(params), RemoteValue.Domain.User)
  val horizontalPadding = named(HostFramedWearWidgetDocument.HostFrame.HorizontalPadding)
  val verticalPadding = named(HostFramedWearWidgetDocument.HostFrame.VerticalPadding)
  val cornerRadius = named(HostFramedWearWidgetDocument.HostFrame.CornerRadius).asRemoteDp()
  val baseModifier = RemoteModifier.fillMaxSize().clip(RemoteRoundedCornerShape(cornerRadius))
  val boxModifier =
    if (background.isEmpty()) baseModifier.background(surfaceContainerLowColor) else baseModifier
  RemoteBox(modifier = boxModifier) {
    if (!background.isEmpty()) {
      RemoteCanvas(RemoteModifier.fillMaxSize()) {
        val paint = RemotePaint()
        background.foldIn(Unit) { _, element ->
          with(element.brush) { applyTo(paint, size) }
          drawRect(paint = paint)
        }
      }
    }
    RemoteBox(
      modifier =
        RemoteModifier.fillMaxSize()
          .padding(
            horizontal = horizontalPadding.asRemoteDp(),
            vertical = verticalPadding.asRemoteDp(),
          ),
      content = { content() },
    )
  }
}
