package com.example.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.R
import kotlin.math.max
import kotlin.math.min

/**
 * Holds sliced 16x16 world tiles (from 64x32 4x2 tileset) and the 16x32 vertical door sprite.
 * Decoded with inScaled = false so pixel art remains crisp at exact native resolution,
 * ready to be swapped seamlessly when the user supplies updated artwork later.
 *
 * Grid layout (left -> right, top -> bottom):
 * - Row 0: [0] grassA (Ô 1), [1] roadA (Ô 2), [2] soil (Ô 3), [3] bridge (Ô 4)
 * - Row 1: [0] grassB (Ô 5), [1] roadB (Ô 6), [2] sand (Ô 7), [3] fence (Ô 8, white background stripped)
 */
class RpgTileset(
    val door: ImageBitmap,
    val grassA: ImageBitmap,
    val grassB: ImageBitmap,
    val roadA: ImageBitmap,
    val roadB: ImageBitmap,
    val soil: ImageBitmap,
    val bridge: ImageBitmap,
    val sand: ImageBitmap,
    val fence: ImageBitmap
) {
    companion object {
        fun load(context: Context): RpgTileset? {
            return runCatching {
                val opts = BitmapFactory.Options().apply {
                    inScaled = false
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                val res = context.resources
                val doorBmp = BitmapFactory.decodeResource(res, R.drawable.rpg_door_16x32, opts)
                    ?: return null
                val sheetBmp = BitmapFactory.decodeResource(res, R.drawable.rpg_tileset_64x32, opts)
                    ?: return null

                val tw = (sheetBmp.width / 4).coerceAtLeast(1)
                val th = (sheetBmp.height / 2).coerceAtLeast(1)

                fun slice(col: Int, row: Int): Bitmap {
                    return Bitmap.createBitmap(sheetBmp, col * tw, row * th, tw, th)
                }

                val grassA = slice(0, 0)
                val roadA = slice(1, 0)
                val soil = slice(2, 0)
                val bridge = slice(3, 0)
                val grassB = slice(0, 1)
                val roadB = slice(1, 1)
                val sand = slice(2, 1)
                val fenceCutout = stripWhiteBackground(slice(3, 1))

                RpgTileset(
                    door = doorBmp.asImageBitmap(),
                    grassA = grassA.asImageBitmap(),
                    grassB = grassB.asImageBitmap(),
                    roadA = roadA.asImageBitmap(),
                    roadB = roadB.asImageBitmap(),
                    soil = soil.asImageBitmap(),
                    bridge = bridge.asImageBitmap(),
                    sand = sand.asImageBitmap(),
                    fence = fenceCutout.asImageBitmap()
                )
            }.getOrNull()
        }

        /**
         * Converts white and near-white JPEG compression artifact pixels into transparent alpha
         * while preserving warm brown/ochre wooden fence posts and rails.
         */
        private fun stripWhiteBackground(src: Bitmap): Bitmap {
            val out = src.copy(Bitmap.Config.ARGB_8888, true)
            val w = out.width
            val h = out.height
            val pixels = IntArray(w * h)
            out.getPixels(pixels, 0, w, 0, 0, w, h)
            for (i in pixels.indices) {
                val p = pixels[i]
                val r = AndroidColor.red(p)
                val g = AndroidColor.green(p)
                val b = AndroidColor.blue(p)
                val maxC = max(r, max(g, b))
                val minC = min(r, min(g, b))
                val spread = maxC - minC

                val isBrightWhite = minC >= 205
                val isPaleJpegBg = minC >= 182 && spread <= 38
                val isCreamHighlightBg = r >= 225 && g >= 210 && b >= 165 && spread <= 70
                if (isBrightWhite || isPaleJpegBg || isCreamHighlightBg) {
                    pixels[i] = AndroidColor.TRANSPARENT
                }
            }
            out.setPixels(pixels, 0, w, 0, 0, w, h)
            return out
        }
    }
}
