// The Bedrock side needs a native host. This project holds the bridge shape and the protocol
// helpers, not the injector.
//
// A working Bedrock build needs one of these hosts:
//   * A launcher that loads a native library into Minecraft for Windows / Android (Onix style).
//   * A proxy that sits between the client and the server (RakNet level, for anarchy servers).
//
// Both hosts call the same JavaBridge shape: forward the packet, then let this bridge answer.

plugins {
    java
}

dependencies {
    api(project(":core"))
}
