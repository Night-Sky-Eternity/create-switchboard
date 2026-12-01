# Create: Switchboard

A [Create](https://github.com/Creators-of-Create/Create) add-on for NeoForge 1.21.1. It expands factory gauges and network mechanics.

> [!NOTE]
> Work in progress. Not published yet.\
> Not affiliated with the Create team.

## Planned features

### Factory gauge API (mixin-powered)

A base for adding new gauge types:

- A registry for new gauge types.
- New gauges can share a factory panel block with Create's Factory Gauge.
- New gauges can connect to other gauges.
- New gauges can hook into the logistics network.

### New gauges

- **Threshold Gauge:** sends a request when stock reaches a set amount.
  For example, it can turn nuggets into ingots when you have too many nuggets.
- **Blank Gauge:** only displays an item. It does nothing else.
- More to come.

### Wireless redstone

- **Redstone Transmitter:** pick a block and power it from a distance.
  It works like a Display Link, but for redstone.

### Network tools

- **Network Wand:** stores networks and can reconnect network blocks, such as Stock Links.

## How AI is used

<img src="https://0rwx.com/static/AI-R-dark.svg" alt="AI:R — AI Read" width="160" align="right">

This project is **AI:R** (AI Read), from the [0rwx framework](https://0rwx.com/).

- I write the code.
- AI helps me plan and think about the project structure.
- AI helps me understand dependency code and APIs.
- AI gives feedback, tutoring and debugging help. I am still learning, after all.
- AI may show code snippets. I only use them once I understand them.
  I often retype them to take time to understand them, but I sometimes copy them.

I don't think AI use is evil. Used carefully, it is a good tool for learning and making amazing things.\
What matters to me is that the work is mine, that I understand it and that I learned by going through it.\
See [brainmade.org](https://brainmade.org/) to learn more about the position I share on the controversial use of AI tools.

## License

- The project is licensed under Apache-2.0; see [LICENSE](LICENSE).
- Template files supplied by the [NeoForged Mod Generator](https://neoforged.net/mod-generator/)
  are covered by the MIT license in [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt).
- Some source files contain code copied from [Create](https://github.com/Creators-of-Create/Create),
  which is licensed under MIT. Each of these files keeps Create's copyright and license notice in a comment at the top.
  Create's assets (textures, models, lang files) are all rights reserved and are not copied.

## Credits

- [Stelar](https://github.com/StelarDream)
- [Create](https://github.com/Creators-of-Create/Create) by simibubi and the Create team.
  This project is an add-on for it and reuses a few small parts of its code.
- Project structure initially generated with the [NeoForged Mod Generator](https://neoforged.net/mod-generator/).
