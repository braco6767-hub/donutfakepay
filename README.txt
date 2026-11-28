FakeMoney - kako se koristi
1. Idi na https://fabricmc.net/develop/template/
   Minecraft 1.21.11, Mojang mappings, Java 21, mod name FakeMoney, package com.fakemoney
2. Raspakuj template i kopiraj iz ovog zipa:
   src/main/java/com/fakemoney/FakeMoneyClient.java  -> u template (obrisi ExampleMod fajlove)
   src/main/resources/fabric.mod.json                -> zameni template-ov (proveri id/name/entrypoint)
3. Build: ./gradlew build  (ili GitHub Actions) -> build/libs/fakemoney-1.0.0.jar
4. .jar ubaci u .minecraft/mods uz Fabric API.
Komande: /bal set 10b   i   /pay ime 10m   (k, m, b, t, decimale 1.5m)
