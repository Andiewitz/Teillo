<div align="center">
  <img src="docs/teilo-banner.jpg" alt="Teilo — Aeolia cloud mascot drifting inside soft BLE packet ripples" width="100%" />

  <h1>Teilo</h1>

  <p><strong>An attendance tracking app using BLE packets.</strong></p>

  <p>
    <img src="https://img.shields.io/badge/Platform-Android-3E98DE?style=flat-square&logo=android&logoColor=white" alt="Platform Android" />
    <img src="https://img.shields.io/badge/Kotlin-2.4-6993E0?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
    <img src="https://img.shields.io/badge/UI-Jetpack%20Compose-34A8A6?style=flat-square" alt="Jetpack Compose" />
    <img src="https://img.shields.io/badge/Status-Work%20in%20Progress-EAB05A?style=flat-square" alt="Work in Progress" />
  </p>
</div>

---

## About

**Teilo** is a lightweight attendance tracking app designed around **Bluetooth Low Energy (BLE) packets**—built to make checking into rooms calm, fast, and effortless.

It is currently an **early UI prototype**, so check-ins and room history run on local in-memory placeholder data while the BLE layer is still ahead.

## Current State

### Built so far
- **Aeolia pastel interface** — open sky-and-sea-glass light mode (*Morning Breeze*) and moonlit slate dark mode (*Twilight Cove*)
- **Cloud-puff mascot** — floats calmly when ready and glides on a sea-glass breeze when checked in
- **Check-in & room switcher** — one-tap check in/out flow with live elapsed timer and modal room picker
- **Tide Log & Weekly Breeze chart** — grouped history, room/status filtering, and interactive 7-day bar summary
- **Visit detail & profile** — quiet visit timelines, configurable daily goal (`4h` / `6h` / `8h`), haptics, and theme toggle

### Coming next
- Real **BLE packet** scanning and room broadcasting
- Background presence detection and automatic check-in / check-out
- Persistent storage and multi-device sync

## Stack

- **Kotlin** + **Jetpack Compose** (Material 3)
- **Cupertino** adaptive controls & frosted glass navigation bar (**Backdrop** / **Haze**)
- **Decompose** navigation & **kotlinx.serialization**
- **Coil 3** image loading
- **Fraunces** & **Plus Jakarta Sans** bundled typography

## Note

Teilo is still under active development and not a finished product yet—expect things to evolve as the BLE packet pipeline comes online.
