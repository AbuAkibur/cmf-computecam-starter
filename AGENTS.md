# CMF ComputeCam Agent Guide

## Scope
Build a Camera2-based Android computational photography starter app targeting CMF Phone 2 Pro hardware probes first.
Do NOT attempt to embed proprietary Google Camera binaries.

## Milestones
1. Verify `LensInventory.discover(context)` logs rear logical/physical IDs and front sensor IDs.
2. Add `TextureView` preview and `ImageReader` (`YUV_420_888`) burst capture.
3. Move `HdrBurstMerger` alignment + temporal denoise into NDK/C++ or GPU compute shaders.
4. Export merged JPEGs via `MediaStore` with EXIF metadata.
