# AeroShift 1.0.0
AeroShift shrinks and repositions the complete Android display into a user-defined rectangle.

Features: independent X/Y scaling (free aspect ratio), X/Y position, separate portrait and landscape profiles, an in-app visual preview, a 10-second live system preview, persistent apply, inverse touch mapping, three-finger emergency stop, notification stop.

Requirements: Android 14+ (API 34), Shizuku running and authorized (wireless debugging or root mode), AeroShift accessibility service enabled, OpenGL ES 2.0. Galaxy A6 / Android 10 is not supported by this interactive build.

Implementation: based on the MIT-licensed DuoFold screen capture and touch-forwarding architecture. Shizuku shell captures the physical display excluding the overlay. OpenGL draws the captured frame with affine scale/offset. Accessibility intercepts touch input and the Shizuku bridge injects inverse-mapped coordinates. Content stays on-device in memory. DRM/secure surfaces may appear black. This is a composited display layer, not a native logical-display resize.

Build: GitHub Actions produces the AeroShift-debug-apk artifact.
