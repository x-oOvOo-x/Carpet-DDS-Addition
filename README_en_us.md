# Carpet DDS Addition

[![license](https://img.shields.io/github/license/x-oOvOo-x/Carpet-DDS-Addition?style=flat-square)](LICENSE)
[![issues](https://img.shields.io/github/issues/x-oOvOo-x/Carpet-DDS-Addition?style=flat-square)](https://github.com/x-oOvOo-x/Carpet-DDS-Addition/issues)
[![build](https://github.com/x-oOvOo-x/Carpet-DDS-Addition/actions/workflows/build.yml/badge.svg)](https://github.com/x-oOvOo-x/Carpet-DDS-Addition/actions/workflows/build.yml)
![Minecraft](https://img.shields.io/badge/Minecraft-21_active_targets-orange?style=flat-square)

[中文](README.md) | **English**

A server-side [Carpet mod](https://github.com/gnembon/fabric-carpet) extension for technical survival, providing gameplay, renewable-resource, quality-of-life, and optimization-oriented rules across multiple Minecraft versions.

## Documentation

- [中文规则文档](docs/rules-zh_cn.md)
- [Rules](docs/rules.md)

## Supported Minecraft Versions

Carpet DDS Addition uses a multi-version source/build structure.

There are currently 23 active build and release targets:

`1.14.4` · `1.15.2` · `1.16.5` · `1.17.1` · `1.18.2` · `1.19.4` · `1.20.1` · `1.20.2` · `1.20.4` · `1.20.6` · `1.21.1` · `1.21.3` · `1.21.4` · `1.21.5` · `1.21.8` · `1.21.9` · `1.21.10` · `1.21.11` · `26.1.2` · `26.2` · `26.3` · `26.4` · `26.4.1`

Minecraft versions that reach EOL no longer receive routine feature or compatibility maintenance. Existing historical releases remain available. 

Some rules require newer Minecraft versions. See the [rule documentation](docs/rules.md) for rule-specific minimum versions.

## Rule management

CDA rules belong to the dedicated `carpet-dds-addition` settings manager.
Use `/cda` to view or change them; legacy `/carpet <CDA rule>`
commands remain supported. Persistent CDA settings are stored in the world's
`carpet-dds-addition.conf`; CDA migrates existing rule entries from
`carpet.conf` when upgrading. If an older configuration still uses `shulkerRestock`, rename it to `autoRestock` before migration. Existing values in the separate CDA configuration take precedence.

## License

Carpet DDS Addition is licensed under the **GNU Lesser General Public License v3.0 or later** (`LGPL-3.0-or-later`).

See [LICENSE](LICENSE) for the license text.

## Feedback

Bug reports, compatibility problems, and rule suggestions are welcome through [GitHub Issues](https://github.com/x-oOvOo-x/Carpet-DDS-Addition/issues).
