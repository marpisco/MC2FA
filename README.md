# MC2FA
MC2FA is the classic ConnorLinfoot MC2FA, but with the Google QR Code URL fixed and some minor 1.16-related fixes.

[![Release](https://github.com/marpisco/MC2FA/actions/workflows/release.yml/badge.svg)](https://github.com/marpisco/MC2FA/actions/workflows/release.yml)
[![Latest release](https://img.shields.io/github/v/release/marpisco/MC2FA?display_name=tag)](https://github.com/marpisco/MC2FA/releases/latest)

MC2FA is a **free** two-factor authentication plugin for Bukkit, Spigot & BungeeCord.

## Releases

Download the latest JAR from the [GitHub Releases page](https://github.com/marpisco/MC2FA/releases/latest).
Pushing a `vX.Y.Z` tag builds and publishes a release automatically.

This fork is planned to stay close to the original project. Open a pull request and it will be reviewed for merging.

## Features
- Designed to work out of the box. Just copy the plugin into your plugins folder and restart your server.
- Custom messages and prefix.
- In-game QR display using maps.
- Supports flat file, SQLite or MySQL for key storage. (SQLite and MySQL coming soon)
- Ability to force 2FA for players (or just OP)
- Disables tasks such as player movement, block breaking, chat, inventory changes etc.

## Planned
- BungeeCord support
- MySQL support
- Fallback key, allow players to be given a backup key in the case that they lose their 2FA device
- Admin commands, allow staff to view players with 2FA and disable if needed
- Auto-allow if on the same IP within a certain time (option)

## Requirements
- Bukkit/Spigot 1.8+
- Java 8+
