# Validation — Central Alexa 0.5.2

[Português (Brasil)](../qa-v0.5.2.md) | **English**

Test date: 2026-12-14. Reference TV: Brazilian TCL C6K/G15, Android 14, TCSCore 10.65.12, SmartAlexa 6.13.25.

| Check | Result and scope |
|---|---|
| Update without unlinking | 0.4.1 → 0.5.1 → 0.5.2 in place. The service was paused and confirmed saved before each update. Linked account, native persistence, TCL cloud and SmartAlexa executor returned. |
| 0.5.1 regression | After boot, low-power standby stayed enabled. Volume and power-off commands reached SmartAlexa; Alexa wake did not reach the bridge in this run. |
| 0.5.2 reboot | Boot receiver started the bridge automatically; the Google TV launcher remained in front. Network standby was enabled, low-power standby was disabled again and the app reported an exemption. |
| 0.5.2 Echo standby cycle | Power-off returned success at 20:52:01. The TCL wake packet arrived at 20:53:34, **93 seconds later**. The TV was awake and the bridge still linked and connected. |
| Final localized build | The physical TV checks used the functional APK before localization and the icon/banner update. The final APK was installed over the earlier build on the same C6K. The installed checksum matched the release asset. The dashboard displayed Brazilian Portuguese and the replacement event started the service with the account, cloud, executor and private state intact. On December 20, the owner confirmed volume, power off and wake after a minute in standby via Echo. ADB confirmed the APK checksum, account link and active executor. The available logs did not show the three events from that cycle. |
| Open checks | Overnight standby, Wi-Fi/Ethernet cross-check, fresh linking, actual channel tuning, direct rollback on a physical TV and additional models including P635. |

The tested APK was built from `6b4c47f`. SHA-256: `cc2c8716d8be20d25f747cf9a278ccd1de3eff6a4fa01f3d20d7f883cf780fb0`. Observations apply to this TV and firmware combination. No credentials or raw logs are included.

Final APK SHA-256: `5b6c93c6b6036c8d0344d454a0904dace14efba22b4321f7cb1c3f550ded0663`.

[Release notes](../release-notes-v0.5.2.md) · [Earlier candidacy and controlled test procedure](../qa-v0.5.1.md)
