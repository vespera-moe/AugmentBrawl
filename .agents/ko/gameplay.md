# 게임플레이 변경

[개발 지침](README.md) · [English](../gameplay.md) · **한국어** · [상태 관리](architecture.md)

## 기존 월드와 설정을 유지하며 증강을 바꾸는 순서

1. [Augment](../../src/main/java/moe/vespera/augmentbrawl/core/Augment.java)의 기존 키를 유지한다. 첫 글자(`S`, `G`, `P`)가 등급을 정한다. 쿨타임 글꼴이 열거형 순서를 사용하므로 새 증강은 끝에 붙인다. 한글 이름, 유형, 기본값, 설명을 함께 정한다. 연습 명령에서 공백을 빼고도 구분되는 이름을 쓴다.
2. `Tuning.set`의 단위와 허용 범위를 점검한다. 개수는 `count`, 비율은 `pct`, 시간은 `ticks` 또는 `cd`로 읽는다. 호스트 옵션은 `Option`, 여러 옵션 사이의 제약은 `Rules`에 둔다. 메뉴나 명령의 변경값이 `Settings`를 거쳐 다음 경기에 적용되는지 본다.
3. 기존 `config.yml`, `augments.yml`과 프리셋을 계속 쓸 수 있게 한다. 식별 가능한 옛 형식만 변환한다. 호스트가 조정한 값을 유지하고 전체 결과를 검증한 뒤, 원본을 백업하고 `LocalFiles`로 교체한다. 누락된 키, 사용자 지정 값, 잘못된 파일과 두 번째 새로고침을 `StorageTest`에서 확인한다.
4. [reference-en.txt](../../tools/reference-en.txt)에서 증강은 `ID|Name|Effect`, 선택지가 있는 옵션은 `ENUM_NAME|Label|Choice|Choice` 형태로 작성한다. 본문에는 이름을 쓴다. 두 언어의 원본과 예시를 고치고 `./gradlew writeReference`, `./gradlew verifyReference` 순서로 표를 생성하고 검사한다.
5. 새 아이콘을 만들 때 [PackArt](../../src/icons/java/PackArt.java), `CooldownArt`, 공용 `CooldownFont`를 확인한다. `./gradlew packIcons` 후 `build/icons/icons.png`를 눈으로 확인하고 그림이 바뀌면 [미리보기](../../docs/images/augments.png)도 갱신한다. 아이콘, 메뉴 아이템, 쿨타임이 같은 증강을 가리켜야 한다.

`Game`은 선택 기회마다 전원이 공유할 등급을 한 번 뽑는다. `Draft`는 각 플레이어가 받을 수 있는 활성화된 후보를 한 번 섞는다. 최대 세 장을 보여주고 남은 후보가 있을 때 칸마다 한 번씩 교체할 수 있다. `Loadout`은 중복을 막으며 액티브는 F와 Shift+F 두 칸이다. 후보 소진, 보유 상한, 시간 초과 선택을 테스트한다. 목록이 바뀌면 `CatalogTest`, `DraftTest`, `CooldownTest`의 개수 조건도 검토한다.

## 전투와 투사체

- [유지 기간 표](architecture.md)를 보고 효과가 끝날 때를 정한다. 휘두르기, 직격, 보호막 흡수, 실제 체력 감소 중 어느 시점에 발동하는지 명시한다. 무기 직격 보너스는 `WeaponHits`, 피해 경감은 `Defenses`, 적중 후 반응은 `OnHit`, 특수 기술은 `Techniques`를 확인한다. 피해는 `Combat`을 통과시킨다. 아군, 부활 무적, 치명적인 피해와 연쇄 발동을 검증한다.
- 투사체의 블록·플레이어 충돌은 `Flights`에서 한 틱 동안 이동한 구간 전체를 따라 검사한다. 발사 위치, 소유자, `Path`, `Volley`를 필요한 곳까지 넘긴다. 발사, 반사, 귀환 적중을 따로 검사한다. 낙하하는 화살은 `ArrowRain`, 화면에 보이는 화살은 `ArrowVisuals`에서 확인한다.
- 회귀 사례로 되감는 활시위와 폭죽 전문가를 같이 장착한다. 터진 폭죽은 파편으로 돌아오며 귀환 피해를 줄 수 있고 다시 터지지 않는다. 충돌 지점, 적중 횟수, 화면 모델을 확인한다. 라운드 종료 후 남은 작업이 실행되지 않는지 본다.

## 월드와 화면

- `ArenaWorld`가 만든 지형을 `Terrain`, `CollisionGrid`와 맞춘다. 임시 블록은 `GroundEffects`, `TerrainLedger`로 추적한다. 겹침, 조기 종료, 아군 시야, 충돌과 원상복구를 확인한다. 월드보더가 줄어 바깥에 남은 플레이어가 `Arena.constrain`을 통해 안으로 복귀할 수 있어야 한다.
- `Cooldown`과 `Readout`은 실제 경기 상태를 읽는다. 리소스팩을 수락한 경우와 거절한 경우 모두 `Hud`, `CooldownHud`, 체력바를 확인한다. 만료 직전, 사용 가능 상태, 부활 직후를 비교한다. 한 줄에 여섯 개씩 표시할 때는 `CooldownHud.timerName`에서 서로 겹치지 않는 한글 세 글자 이내의 이름을 쓴다.
- 사수, 피격자, 주변 사람의 화면을 비교한다. `ShotSight`가 사수의 시야를 보호한다. `EffectAudience`는 보는 사람마다 연출량을 관리하고 경고를 표시할 여유를 남긴다. `Feedback`에 저장된 `/ab fx`, `/ab sound` 개인 설정을 따른다. 난전에서도 기본과 간소화 두 단계를 검사한다. `CrowdTest`는 서버 동작을 검사한다. 프레임 수는 실제 클라이언트에서 측정한다.
- 격리한 Paper에서 `/ab practice`, `/ab give 되감는활시위`, `/ab give 폭죽전문가` 순으로 실행하고 허수아비를 쏜다. `/ab stop` 후 장비와 경기장 복구를 확인한다. 팀 상호작용은 두 번째 클라이언트로 확인한다.
