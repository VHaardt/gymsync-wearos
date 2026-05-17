package com.technogym.wear.tile

import android.content.Context
import androidx.wear.protolayout.ActionBuilders
import androidx.wear.protolayout.ColorBuilders
import androidx.wear.protolayout.DimensionBuilders
import androidx.wear.protolayout.LayoutElementBuilders
import androidx.wear.protolayout.ModifiersBuilders
import androidx.wear.protolayout.TimelineBuilders
import androidx.wear.tiles.RequestBuilders
import androidx.wear.tiles.ResourceBuilders
import androidx.wear.tiles.TileBuilders
import androidx.wear.tiles.TileService
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture

class GymSyncTileService : TileService() {

    override fun onTileRequest(
        requestParams: RequestBuilders.TileRequest,
    ): ListenableFuture<TileBuilders.Tile> {
        val prefs = getSharedPreferences("app_settings", Context.MODE_PRIVATE)
        val planName = prefs.getString("last_plan_name", null)
        val lastMs = prefs.getLong("last_workout_time", 0L)
        return Futures.immediateFuture(buildTile(planName, lastMs))
    }

    override fun onResourcesRequest(
        requestParams: RequestBuilders.ResourcesRequest,
    ): ListenableFuture<ResourceBuilders.Resources> =
        Futures.immediateFuture(ResourceBuilders.Resources.Builder().setVersion("1").build())

    private fun buildTile(planName: String?, lastMs: Long): TileBuilders.Tile {
        val ageLabel = when {
            lastMs == 0L -> "Inizia ora"
            else -> {
                val days = ((System.currentTimeMillis() - lastMs) / 86_400_000L).toInt()
                when (days) {
                    0 -> "Oggi"
                    1 -> "Ieri"
                    else -> "$days giorni fa"
                }
            }
        }

        val launchClick = ModifiersBuilders.Clickable.Builder()
            .setOnClick(
                ActionBuilders.LaunchAction.Builder()
                    .setAndroidActivity(
                        ActionBuilders.AndroidActivity.Builder()
                            .setPackageName("com.technogym.wear")
                            .setClassName("com.technogym.wear.MainActivity")
                            .build()
                    )
                    .build()
            )
            .build()

        val root = LayoutElementBuilders.Box.Builder()
            .setWidth(DimensionBuilders.expand())
            .setHeight(DimensionBuilders.expand())
            .setVerticalAlignment(LayoutElementBuilders.VERTICAL_ALIGN_CENTER)
            .setModifiers(ModifiersBuilders.Modifiers.Builder().setClickable(launchClick).build())
            .addContent(
                LayoutElementBuilders.Column.Builder()
                    .setHorizontalAlignment(LayoutElementBuilders.HORIZONTAL_ALIGN_CENTER)
                    .addContent(tileText("GymSync", 16f, 0xFFFFFFFF.toInt()))
                    .addContent(tileSpacer(6f))
                    .addContent(tileText(planName ?: "Nessun piano", 12f, 0xCCFFFFFF.toInt()))
                    .addContent(tileSpacer(3f))
                    .addContent(tileText(ageLabel, 10f, 0x99FFFFFF.toInt()))
                    .build()
            )
            .build()

        return TileBuilders.Tile.Builder()
            .setResourcesVersion("1")
            .setFreshnessIntervalMillis(3_600_000L)
            .setTileTimeline(
                TimelineBuilders.Timeline.Builder()
                    .addTimelineEntry(
                        TimelineBuilders.TimelineEntry.Builder()
                            .setLayout(LayoutElementBuilders.Layout.Builder().setRoot(root).build())
                            .build()
                    )
                    .build()
            )
            .build()
    }

    private fun tileText(content: String, sizeSp: Float, colorArgb: Int) =
        LayoutElementBuilders.Text.Builder()
            .setText(content)
            .setFontStyle(
                LayoutElementBuilders.FontStyle.Builder()
                    .setSize(DimensionBuilders.sp(sizeSp))
                    .setColor(ColorBuilders.argb(colorArgb))
                    .build()
            )
            .build()

    private fun tileSpacer(dp: Float) =
        LayoutElementBuilders.Spacer.Builder()
            .setHeight(DimensionBuilders.dp(dp))
            .build()
}
