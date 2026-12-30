# ClickThrough Server

A server-side multi-loader implementation of the `ClickThrough` mod for
Minecraft. Right-clicking a wall sign, item frame, glow item frame, or painting
opens the container mounted directly behind it, completely compatible with
vanilla clients.

It also allows for individual players to disable it, with the command
`/clickthrough [enable|disable]`

This data is stored in `config/clickthrough-server/players.json`

## Supported versions

| Minecraft     | Fabric | NeoForge | Quilt |
| ------------- | ------ | -------- | ----- |
| 26.4 - 26.4.1 | Yes    | Yes      | Yes   |
| 26.3          | Yes    | Yes      | Yes   |
| 26.2          | Yes    | Yes      | Yes   |
| 26.1 - 26.1.2 | Yes    | Yes      | Yes   |
| 1.21.11       | Yes    | Yes      | No    |
| 1.21.1        | Yes    | Yes      | No    |

Fabric also requires Fabric API.

## Behaviour

This is configurable per object type in `config/clickthrough-server/config.json`

```json
{
  "version": 2,
  "modes": {
    "SIGNS": "NORMAL_WHEN_SNEAKING",
    "ITEM_FRAMES": "NORMAL_WHEN_SNEAKING",
    "GLOW_ITEM_FRAMES": "NORMAL_WHEN_SNEAKING",
    "PAINTINGS": "NORMAL_WHEN_SNEAKING"
  }
}
```

Each mode accepts one of:

- `NORMAL`                      - click-through disabled, vanilla behaviour.
- `NORMAL_WHEN_SNEAKING`        - click-through by default, normal while sneaking.
- `CLICKTHROUGH_WHEN_SNEAKING`  - normal by default, click-through while sneaking.

Spawn protection and claim mods still apply to the container.

A config file that can't be read is renamed to `.bak` and reset.

## Contributing

See [CONTRIBUTING.md](CONTRIBUTING.md).
