package template.core.map.route.google

import template.core.common.Location

private const val PRECISION = 1e5
private const val CHAR_OFFSET = 63
private const val CHUNK_BITS = 5
private const val CHUNK_MASK = 0x1f
private const val CONTINUATION_BIT = 0x20

internal fun decodePolyline(encoded: String): List<Location> {
    var index = 0

    fun nextDelta(): Int {
        var value = 0
        var shift = 0
        do {
            val chunk = encoded[index++].code - CHAR_OFFSET
            value = value or ((chunk and CHUNK_MASK) shl shift)
            shift += CHUNK_BITS
        } while (chunk >= CONTINUATION_BIT)
        return if (value and 1 == 1) (value shr 1).inv() else value shr 1
    }

    var lat = 0
    var lon = 0
    return buildList {
        while (index < encoded.length) {
            lat += nextDelta()
            lon += nextDelta()
            add(Location(lat = lat / PRECISION, lon = lon / PRECISION))
        }
    }
}
