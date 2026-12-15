# Preview6 opt-in Android cadence diagnostic (research only)

Adds debug-only opt-in via the existing chooser, inactive by default. Separates nominal panel mode, app-reported cadence, HUD render requests, GL callbacks and contention; does not measure EGL SurfaceView presentation or assert physical display FPS. No refresh vote, change to simulation, or released package. Android Java8/API35 + D8 and five deterministic clock gates passed. No user logs or device data are included.

SHA-256: e20c21ab385a165c1157b03391d5a9c528e80276a5e6c16e6ce933f7957af442
