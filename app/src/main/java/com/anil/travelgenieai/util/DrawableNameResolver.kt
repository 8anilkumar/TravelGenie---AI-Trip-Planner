package com.anil.travelgenieai.util

import android.content.Context

/**
 * Resolves [imageRef] to a drawable or mipmap resource id for use with [androidx.compose.ui.res.painterResource].
 *
 * **In JSON (`res/raw/popular_destinations.json`), set `imageUrl` to one of:**
 * - **Drawable / mipmap name only** (no extension), e.g. `"photo_bali"` for `res/drawable/photo_bali.webp`
 * - **Optional prefixes** (stripped): `@drawable/`, `drawable:`, or a path-like string — last segment is used, extension removed if present
 * - **Remote URL** — if the value starts with `http://` or `https://`, this returns `0` (use Coil or similar for those)
 *
 * Add real files under `res/drawable/` or `res/drawable-nodpi/`; the **resource name** must match the JSON string.
 */
fun resolveLocalImageResId(context: Context, imageRef: String): Int {
    val ref = imageRef.trim()
    if (ref.isEmpty()) return 0
    if (ref.startsWith("http://", ignoreCase = true) || ref.startsWith("https://", ignoreCase = true)) {
        return 0
    }

    var name = ref.substringAfterLast('/').substringBefore('?')
    if (name.contains('.')) {
        name = name.substringBeforeLast('.')
    }
    name = name
        .removePrefix("@drawable/")
        .removePrefix("@mipmap/")
        .removePrefix("drawable:")
        .removePrefix("mipmap:")
        .trim()
    if (name.isEmpty()) return 0

    var id = context.resources.getIdentifier(name, "drawable", context.packageName)
    if (id == 0) {
        id = context.resources.getIdentifier(name, "mipmap", context.packageName)
    }
    return id
}
