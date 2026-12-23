# AugmentBrawl

Start with the [development workflow](.agents/README.md) or [한국어 개발 지침](.agents/ko/README.md). Follow the instructions for the work at hand. Paths in commands are relative to the directory containing `gradlew`.

| Task | English | 한국어 |
| --- | --- | --- |
| Find the owner of state, a tick or a side effect | [Architecture](.agents/architecture.md) | [아키텍처](.agents/ko/architecture.md) |
| Change an augment, combat, map, HUD or effects | [Gameplay changes](.agents/gameplay.md) | [게임플레이 변경](.agents/ko/gameplay.md) |
| Change packaging, CI or a deployment | [Release process](.agents/release.md) | [릴리즈와 배포](.agents/ko/release.md) |

## Rules for every change

- Trace the caller, the owner of the rule and the observable result before editing. Check the same path after editing. Preserve unrelated work.
- Keep game rules in `core`. Cross into Paper through `Arena` and `PaperArena`. Make damage, cooldowns and collision independent of what a client can render.
- **Use augment names in player-facing text.** Reserve codes such as `S02` and `G01` for internal engineering work. Keep codes out of player guides, examples, patch notes, release titles and summaries, including parentheses and table headings. Use the localized name for each language. Keep machine keys stable.
- Respect existing player saves, host settings and contributor attribution. Keep private records, credentials and live server files out of the repository.
- Clarify ambiguous player-facing rules before implementing them. Obtain explicit approval before introducing an environment variable. Confirm deployment impact and timing before publishing a stable release or changing a running server.
- A local change grants no authority to publish, restart a service or post to another repository. Report exactly what was tested and where the result is available.

Keep these instructions short. When a responsibility, command or release step changes, update the corresponding English and Korean instructions together.
