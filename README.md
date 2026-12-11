# ShrubDeaths

Posts every player death on your [Paper](https://papermc.io) server to Discord, worded exactly as the game says it.

[![Typing different names and seeing how each death message is escaped for Discord](docs/film.gif)](https://tann2019.github.io/shrub-deaths/)

**[Try the interactive guide](https://tann2019.github.io/shrub-deaths/)**, with a box for trying awkward names.

## Install

1. Download the jar from [Releases](https://github.com/Tann2019/shrub-deaths/releases/latest).
2. Put it in your server's `plugins` folder and restart.
3. In Discord, open the channel's settings, then Integrations, then Webhooks, and copy a new webhook's URL into `discord-webhook` in `plugins/ShrubDeaths/config.yml`.
4. Run `/shrubdeaths reload`, then `/shrubdeaths test`.

It needs Paper 26.3 and Java 25. Players don't install anything.

## How it works

Someone dies, and the channel gets `💀 Steve was slain by Zombie`.

- Names show exactly as typed. `_Steve_` doesn't turn italic, and a zombie called `@everyone` pings nobody.
- It only needs a webhook, so there's no bot to run. If you already run the [Discord Statusbot](https://modrinth.com/plugin/discord-statusbot) plugin, leave the webhook blank and it posts through that.
- If Discord says to slow down, it waits and tries once more. If the webhook has been deleted, the console says so.

Keep the webhook URL secret: anyone who has it can post in that channel. The plugin never writes it to the log.

## Commands

| Command | What it does |
| --- | --- |
| `/shrubdeaths preview` | Shows what a death would look like and where it would go. Posts nothing |
| `/shrubdeaths test` | Posts a test message |
| `/shrubdeaths reload` | Reloads `config.yml` |

All three need `shrubdeaths.admin`, which ops have.

## Settings

`format` is the line that gets posted. It can use `%message%`, `%player%` and `%world%`. `enabled: false` turns posting off.

## Build it yourself

With JDK 25:

```sh
./gradlew build
```

The jar ends up in `build/libs`.

## Credits

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.

[MIT licence](LICENSE)
