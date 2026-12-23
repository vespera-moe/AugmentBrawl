# 아키텍처와 상태 관리

[개발 지침](README.md) · [English](../architecture.md) · **한국어** · [게임플레이 변경](gameplay.md)

## 규칙과 서버의 경계

[Paper 패키지](../../src/main/java/moe/vespera/augmentbrawl/)가 플레이어, 월드, 인벤토리, 네트워크와 화면을 맡는다. [core](../../src/main/java/moe/vespera/augmentbrawl/core/)는 자바 타입, 경기장 중심 기준의 `Vec` 좌표, 경기 틱과 시드가 있는 난수로 판정한다. Bukkit, 패킷, 파일 접근과 실제 시각에 의존하는 타이머는 Paper 쪽에 둔다.

```text
Commands / Menus → Lobby / Settings → Game → Draft → Loadout
Inputs / Kit     → Battle → Motion / Techniques / Flights / ArrowRain / Fields
                         → Combat → WeaponHits / Defenses / OnHit
                              ↓
                         Arena 인터페이스
                              ↓
                         PaperArena → 월드, 충돌, 모델, 연출
Game / Fighter → Cooldown / Readout → Hud / CooldownHud / HealthBars
```

새 판정에 월드 조회나 변경이 필요하면 [Arena](../../src/main/java/moe/vespera/augmentbrawl/core/Arena.java)에 계약을 정의한다. [PaperArena](../../src/main/java/moe/vespera/augmentbrawl/PaperArena.java)에 구현하고 [Fixture](../../src/test/java/moe/vespera/augmentbrawl/core/Fixture.java)로 동작을 검증한다. 경기와 월드는 메인 스레드에서만 변경한다.

## 필드를 추가하기 전에 초기화 시점을 정한다

| 유지 기간 | 담당 코드 | 예시와 초기화 규칙 |
| --- | --- | --- |
| 경기 사이 | `Settings`, `PlayerState`, `Feedback` | 저장한 규칙, 플레이어 복구 정보, 개인 설정은 별도 키를 쓴다. 새 경기는 `Rules`와 `Tuning`의 복사본을 사용한다. |
| 한 경기 | [Fighter](../../src/main/java/moe/vespera/augmentbrawl/core/Fighter.java), `Loadout`, [MatchProgress](../../src/main/java/moe/vespera/augmentbrawl/core/MatchProgress.java) | 선택한 증강, 점수, 누적 피해, 성장치, 채광 진행도는 사망과 라운드 전환, 연장전을 거쳐 유지된다. 새 경기에서는 처음부터 시작한다. |
| 한 라운드 | [RoundState](../../src/main/java/moe/vespera/augmentbrawl/core/RoundState.java) | 참가 여부, 부활 예정 시각, 첫 기여 여부, 공통·대상별 쿨타임을 관리한다. 부활해도 쿨타임은 남는다. `startRound`에서 교체하고 연장전 재경기인 `startRematch`에서는 불사조 사용 여부만 넘긴다. |
| 한 목숨 | [Life](../../src/main/java/moe/vespera/augmentbrawl/core/Life.java) | `spawn`이 일련번호를 높이고 체력, 보호막, 피격 무적, 표식, 이동 상태, 되감기 기록과 화면 피드백을 새로 만든다. 태엽 풀린 검의 재타격 간격은 피격자가 갖는다. |
| 한 공격 | `Path`, `Volley`, `Flights`, `Combat.Rocket` | 한 번에 쏜 화살들은 대상별 제한과 치명타 판정을 공유한다. 폭죽 하나는 한 번만 폭발한다. 지연 효과에도 원래 공격의 발동 경로를 넘긴다. |
| 화면을 보는 사람별 한 틱 | `EffectAudience.View` | 각 클라이언트로 보낼 패킷과 파티클 한도를 매 틱 새로 계산한다. 장식이 줄어도 위험 경고를 유지한다. |

예를 들어 나이테는 `MatchProgress`에 성장치를 쌓고, `RoundState.contributed`로 이번 라운드의 첫 기여 보상을 결정한다. 최대 체력이 올라도 즉시 회복되지는 않는다. 다음 부활 때 늘어난 최대 체력으로 시작하는지 [FighterLifecycleTest](../../src/test/java/moe/vespera/augmentbrawl/core/FighterLifecycleTest.java)에서 함께 확인한다.

## 한 틱의 순서

1. [AugmentBrawl](../../src/main/java/moe/vespera/augmentbrawl/AugmentBrawl.java)이 전투 중 자세와 활을 당기는 상태를 수집한다. [Game.tick](../../src/main/java/moe/vespera/augmentbrawl/core/Game.java)을 호출하고 `epoch`가 바뀌면 단계 전환을 처리한다.
2. 기본 순서는 `COUNTDOWN → PICK → FIGHT → ROUND_END`다. 선택과 전투를 반복한 뒤 최종 동점이면 선두끼리 `OVERTIME`에 들어간다. 동시 탈락은 설정한 동점 규칙을 따른다. `RESULT` 뒤에는 `CLOSED`로 넘어간다.
3. 전투 중 [Battle.tick](../../src/main/java/moe/vespera/augmentbrawl/core/Battle.java)이 월드보더, 부활, 위치 기록과 환경을 확인하고 살아 있는 플레이어별 기술, 이동과 전투를 처리한다. 이어서 예약 작업, 장판, 투사체를 갱신한다. Paper가 경기장, 장비와 HUD를 동기화한다.
4. 연쇄 반응은 `Battle.react`, 라운드 안의 예약 작업은 `after`, 같은 목숨에만 적용할 작업은 `laterLife`로 처리한다. 상대의 생존도 필요하면 일련번호를 따로 확인한다. `Path.child`로 분기할 때 같은 플레이어의 같은 증강이 재진입하지 않도록 검사한다. 전투 종료 시 대기 작업을 버리고 `Arena.clearRound`를 호출한다.

## 검 한 번이 적중하기까지

`Inputs.attack`이 공격 가능 여부를 확인하고 기본 피해가 중복으로 들어가지 않게 막는다. 무기 충전을 초기화하기 전에 충전율을 읽는다. `Combat.swing`이 사거리와 피격 간격을 확인하고 직격 처리를 예약한다.

[WeaponHits](../../src/main/java/moe/vespera/augmentbrawl/core/WeaponHits.java)가 치명타, 무기 보너스, 첫 적중과 무기별 효과를 계산한다. [Combat.impact](../../src/main/java/moe/vespera/augmentbrawl/core/Combat.java)가 방어 효과, 보호막 흡수, 실제 체력 감소와 피해 집계를 처리한다. Paper에 피격을 알린 뒤 불사조 또는 사망을 처리하고, 생존한 공격자와 방어자의 후속 효과를 판정한다. 보호막이 흡수한 양인 `absorbed`와 실제 감소량인 `lost`를 구분한다. 흡혈은 실제 감소량만 쓴다.

피해가 들어가도 소리가 빠진다면 `PaperArena.hit → Effects.hit`부터 살핀다. 피해 자체가 빠진다면 적중 조건과 `Combat.impact`를 확인한다. [HitResolutionTest](../../src/test/java/moe/vespera/augmentbrawl/core/HitResolutionTest.java)에서 두 결과를 대조한다.

## 복구와 저장

- 장비를 지급하기 전에 플레이어 상태를 저장한다. 이탈, 종료, 시작 실패 때 복구한다. 실패하면 다시 접속하거나 `/ab restore`로 재시도할 수 있게 복구 기록을 남긴다.
- `ArenaWorld`는 전용 월드의 소유권을 검사한다. 소유 표식, 충돌 지도, 임시 지형 기록을 일치시키고 강제 종료 때도 라운드 자원을 정리한다.
- `Reports.record`는 연습 이외의 완료된 경기 결과를 메인 스레드에서 복사한다. 백그라운드에서는 `results/` 아래에 JSON을 기록한다. Bukkit 객체를 작업 스레드에 넘기지 않는다. 외부 DB는 필요 없다.
