# Death state recovery (partial, unreleased)
Source authority: provided S60 SIS, documented ARM virtual address offsets. N-Gage footage is only a visual cross-check.

- 0x43f68 world callback, after its four microsteps: shrink body units by four when >4, otherwise by one until at most one; reaching one starts the explosion on that update. Public collision rules are not replaced here.
- 0x1df54 with 0x1e104–0x1e138: counter rises once per update. Start fade 4096; first decrease at count33, reaches zero at40, sets the ended flag at41; 0x44044 then observes it on the next update and emits the body death flag.
- 0x26a20–0x26a70 consumes the death flag, charges one life, and enters game state 10. It is distinct from level completion and from non-fatal wall damage.
- Android holds the scene at the old head, removes length in the shrink phase, then displays the original snake-explosion BIX as a presentation adapter instead of the prior same-frame reset. The native CExplosion fragment physics/orientation and the separate 25-frame planar snake_death_effect's exact dispatcher are not ported. Existing respawn/OVER runs after the completed explosion handshake; native state10 camera/countdown still requires its own reconstruction. No BIX frame interpolation speed is treated as native.
- The required Java test executes hard-wall contact without death, lethal depletion, self-hit, last-life defer, level completion, and one valid aperture transition in the existing Android map logic. This is not true Android display acceptance or original edge-flip timing parity. No CI, no APK.
