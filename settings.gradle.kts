rootProject.name = "mokksy-site"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

// Prefer a local mokksy checkout over published artifacts so docs knit/tests see a coherent dependency graph.
if (file("../mokksy").isDirectory) includeBuild("../mokksy")

include(
    ":docs",
)
