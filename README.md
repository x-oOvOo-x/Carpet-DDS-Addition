# Carpet DDS Addition

[![license](https://img.shields.io/github/license/x-oOvOo-x/Carpet-DDS-Addition?style=flat-square)](LICENSE)
[![issues](https://img.shields.io/github/issues/x-oOvOo-x/Carpet-DDS-Addition?style=flat-square)](https://github.com/x-oOvOo-x/Carpet-DDS-Addition/issues)
[![build](https://github.com/x-oOvOo-x/Carpet-DDS-Addition/actions/workflows/build.yml/badge.svg)](https://github.com/x-oOvOo-x/Carpet-DDS-Addition/actions/workflows/build.yml)
![Minecraft](https://img.shields.io/badge/Minecraft-21_active_targets-orange?style=flat-square)

**中文** | [English](README_en_us.md)

这是一个纯服务端 [Carpet mod](https://github.com/gnembon/fabric-carpet) 扩展，面向技术生存，提供玩法调整、资源可再生、生存便利以及性能优化相关规则，并支持多个 Minecraft 版本。


## 文档

- [规则文档](docs/rules-zh_cn.md)
- [English Rules](docs/rules.md)

## 支持版本

Carpet DDS Addition 使用多版本源码及构建结构。

当前主动构建与发布目标共 23 个：

`1.14.4` · `1.15.2` · `1.16.5` · `1.17.1` · `1.18.2` · `1.19.4` · `1.20.1` · `1.20.2` · `1.20.4` · `1.20.6` · `1.21.1` · `1.21.3` · `1.21.4` · `1.21.5` · `1.21.8` · `1.21.9` · `1.21.10` · `1.21.11` · `26.1.2` · `26.2` · `26.3` · `26.4` · `26.4.1`

已结束支持的 Minecraft 版本不会继续获得常规新功能与兼容维护；已有历史发行文件仍然保留。

部分规则仅支持较新的 Minecraft 版本，具体最低版本请查看[规则文档](docs/rules-zh_cn.md)。

## 规则管理

CDA 规则使用独立的 `carpet-dds-addition` 管理器，推荐通过 `/cda` 命令查看和修改；原 `/carpet <CDA规则>` 命令继续兼容。规则持久配置位于世界目录的 `carpet-dds-addition.conf`，旧 `carpet.conf` 中的 CDA 规则项会在升级时迁移。 如果旧配置中仍使用 `shulkerRestock`，请先改为 `autoRestock`；已有独立配置中的对应值优先保留。

## 许可证

Carpet DDS Addition 使用 **GNU Lesser General Public License v3.0 或任何后续版本**（`LGPL-3.0-or-later`）。

完整许可证文本见 [LICENSE](LICENSE)。

## 反馈

如遇到 Bug、版本兼容问题，或希望提出新的规则建议，可通过 [GitHub Issues](https://github.com/x-oOvOo-x/Carpet-DDS-Addition/issues) 反馈。
