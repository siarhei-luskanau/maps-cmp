import java.util.Properties

fun hereAccessKeyID(properties: () -> Properties): String =
    (
        System.getProperty("hereAccessKeyID")
            ?: properties().getProperty("hereAccessKeyID")
    ).orEmpty()

fun hereAccessKeySecret(properties: () -> Properties): String =
    (
        System.getProperty("hereAccessKeySecret")
            ?: properties().getProperty("hereAccessKeySecret")
    ).orEmpty()

fun isDataStubEnabled(properties: () -> Properties) =
    (
        System.getProperty("IS_DATA_STUB_ENABLED")
            ?: properties().getProperty("IS_DATA_STUB_ENABLED")
    ).toBoolean()

fun googleMapsApiKey(properties: () -> Properties): String =
    (
        System.getProperty("googleMapsApiKey")
            ?: properties().getProperty("googleMapsApiKey")
    ).orEmpty()

enum class MapsProvider { HERE, GOOGLE }

fun mapsProvider(properties: () -> Properties): MapsProvider {
    val value =
        (
            System.getProperty("MAPS_PROVIDER")
                ?: properties().getProperty("MAPS_PROVIDER")
        ).orEmpty().trim()
    if (value.isEmpty()) return MapsProvider.HERE
    return requireNotNull(MapsProvider.entries.find { it.name.equals(value, ignoreCase = true) }) {
        "Unknown MAPS_PROVIDER '$value'. Supported values: ${MapsProvider.entries.joinToString()}"
    }
}
