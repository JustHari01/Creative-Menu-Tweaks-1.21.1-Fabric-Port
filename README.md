# Creative Menu Tweaks for Fabric 1.21.1

Unofficial port of [Creative Menu Tweaks by GoopSwagger](https://modrinth.com/mod/creative-menu-tweaks) from [the 1.21.5 source](https://github.com/Lucifixion/CreativeMenuTweaks/tree/1ec0a1f4877e8211cfd1e5d0ac90c78fc1bbd853). MIT license.

Install Fabric API and this jar on the client for tab movement, tooltips and click sounds. Install both on the server too for datapack tabs. Use Java 21. An example group is in server-resources/data/probe/itemgroup/test.json. Copy the data folder into a 1.21.1 datapack next to pack.mcmeta and reload.

Changes include the 1.21.1 rendering calls and packet codecs, tab overlay alignment, optional anchors, correct HEAD placement, separate server and client group state, and checking payload support before sending groups.

## Build and verification

Use Gradle 8.14.3 with Java 21. Run the following separately, with no game session using the test directory.

- gradle -b check.gradle clean runClient loads mixin targets before opening a window and exits. This does not validate the rendered UI, input or audio.
- gradle -b server.gradle clean runServer uses an isolated test server. Configure run/server.properties with server-ip=127.0.0.1 and server-port=0 and accept the Minecraft EULA before testing. The probe checks datapack loading, retention after clearing client state, packet serialization and insertion order.
- gradle clean build produces the release in build/libs without the probes or sample datapack.

This unofficial port was developed with AI assistance.
