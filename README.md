# Android Resampler

This is a simple Audio Resampler
using [Oboe Resampler](https://github.com/google/oboe/blob/main/src/flowgraph/resampler/README.md#building-the-resampler)
in order to change Channel and SampleRate.

## Unity (Android) Integration

A Unity-friendly static bridge is provided at `io.github.nailik.androidresampler.unity.UnityResamplerBridge` so you can call this resampler from C# via `AndroidJavaClass`.

### Steps

- Build/publish the `androidresampler` AAR and include it in your Unity project under `Assets/Plugins/Android/`.
- The AAR already bundles the native `libandroidresampler.so` and includes consumer keep rules for R8/ProGuard.
- Use the following C# example to create, process, and dispose a resampler instance:

```csharp
using UnityEngine;

public class AndroidResamplerExample : MonoBehaviour
{
    private AndroidJavaClass bridge;
    private long handle;

    void Start()
    {
        bridge = new AndroidJavaClass("io.github.nailik.androidresampler.unity.UnityResamplerBridge");
        // qualityIndex: 0=FASTEST, 1=LOD, 2=MEDIUM, 3=HIGH, 4=BEST
        handle = bridge.Call<long>(
            "create",
            2,      // MEDIUM
            2,      // input channels: 2 (stereo)
            44100,  // input sample rate
            2,      // output channels: 2 (stereo)
            48000   // output sample rate
        );
    }

    void OnDestroy()
    {
        if (bridge != null && handle != 0)
        {
            bridge.Call("dispose", handle);
            handle = 0;
        }
    }

    // Provide PCM16 LE data to resample
    public byte[] Resample(byte[] pcm16Le)
    {
        return bridge.Call<byte[]>("process", handle, pcm16Le);
    }
}
```

## How to Use

- Add to dependencies

```
implementation("io.github.nailik:androidresampler:0.3")
```

- create the Configuration with input and output settings.

```
val configuration = ResamplerConfiguration(
    quality = ResamplerQuality.BEST,
    inputChannel = ResamplerChannel.STEREO,
    inputSampleRate = 441800,
    outputChannel = ResamplerChannel.MONO,
    outputSampleRate = 16000
)
```

- create the resampler, this also creates the OboeAudioProcessor

```
val resampler = Resampler(configuration)
```

- to convert audio send in a `ByteArray` and you get back a `ByteArray`
- Note: in case of same input and output configuration the input `ByteArray` is just send back
  directly

```
val data: ByteArray = resampler.resample(recordedAudio)
```

- dispose the resampler when finished, note it cannot be used anymore afterwards
- `isDisposed` can be used to check if resampler was disposed already

```
resampler.dispose()
val isDisposed = resampler.isDisposed
```