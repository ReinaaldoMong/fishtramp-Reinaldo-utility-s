# Verification notes

Target: Minecraft 1.21.1, NeoForge 21.1.172, JDK 21.

## Completed

- Compiled production JAR for version 1.2.1.
- Basic-trap in-game functionality reported working by Reinaldo Monge.
- Standalone Java checks for 6/16 output slots, complete menu index ranges and 90/45-second tier intervals.
- Resource JSON parsing and recipe ingredient/pattern checks.
- Verified eight diamond corner elements in the upgraded model.
- Verified compiled-JAR version, displayed name, namespace and creative-tab translations.

## Still to check in Minecraft

- Craft both traps from their documented recipes and confirm recipe-book entries.
- Open the Reinaldo utility's creative tab and verify its icon and both entries.
- Verify placement rules, water removal, seed exhaustion, normal and Shift-click inventory interactions.
- Observe 90-second basic and 45-second diamond catches at 20 TPS.
- Confirm junk and enchanted treasure can be stored alongside fish.
- Fill output slots; confirm the pending catch waits without consuming extra seeds or rerolling.
- Save/reload basic and diamond inventories with a pending catch.
- Update an existing 1.0.0 world without losing basic traps or their contents.
- Check block drops and seed/catch drops in survival.
- Run a dedicated NeoForge server with matching clients, including two players accessing one trap.

Compilation is not a substitute for these gameplay checks. Do not label a release as extensively tested until these checks have actually been performed.
