# TCL Alexa Bridge 0.5.0-rc.1 — Central Alexa

Testing candidate. **0.4.1 remains stable.** The candidate uses versionCode 12 and the same release signing certificate. A direct downgrade to versionCode 11 is usually blocked; do not uninstall to force it because it removes bridge data.

- Native Aurora TV interface and remote-oriented setup.
- Guided voice diagnostics separate command receipt, native callback, and user-confirmed TV behavior.
- Standby measurement observes screen transitions and asks how the television woke. A separate action attempts to restore the prior power settings.
- Voice test prompts for HDMI, apps, mute and playback use the existing TCL path. A favorite channel, including a subchannel such as 30.1, is stored locally as text for a voice test.
- The candidate can install on Android 11/API 30 and newer. Android 11 models, including the P635, have not been validated. Compatible TTVSCore and SmartAlexa components are still required.

The signed build and local checks passed. The candidate has not yet been run on a physical TCL TV, and channel tuning, power setting restoration, extended standby, link-preserving upgrade and new-model support are still pending. See the [Portuguese validation matrix](../qa-v0.5.0-rc.1.md) for the exact scope and test sequence.
