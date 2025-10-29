# Keep the Unity bridge API for reflection access from Unity
-keep class io.github.nailik.androidresampler.unity.** { *; }

# Keep the JNI binding class and its native methods to prevent mismatches
-keep class io.github.nailik.androidresampler.processor.OboeAudioProcessor { *; }

# Keep core public API surface to ease integration
-keep class io.github.nailik.androidresampler.Resampler { *; }
-keep class io.github.nailik.androidresampler.ResamplerConfiguration { *; }
-keep class io.github.nailik.androidresampler.data.** { *; }







