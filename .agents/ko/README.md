# 증강 난투전 개발 지침

[저장소 공통 지침](../../AGENTS.md) · [English](../README.md) · **한국어**

명령은 `gradlew`가 있는 저장소 루트에서 실행한다. Java 21, 저장소의 Gradle 래퍼, Paper 1.21.11, Python 3.11 이상을 사용한다. Windows에서는 `gradlew.bat`을 쓴다.

## 작업별 출발점

| 바꾸려는 동작 | 먼저 읽을 곳 | 관련 테스트 |
| --- | --- | --- |
| 대기실, 팀 배정, 증강 추첨, 연장전 | [경기 흐름](architecture.md), `Game`, `Draft`, `Loadout`, `Teams` | `GameTest`, `DraftTest`, `PaperTest` |
| 체력, 중첩, 피해, 쿨타임 | [상태와 전투](architecture.md), [증강 변경](gameplay.md) | `FighterLifecycleTest`, `HitResolutionTest`, `CombatTest`, `TankTest`, `CooldownTest` |
| 화살, 검 기술, 이동, 지형 | [게임플레이 변경](gameplay.md) | `RangedTest`, `TechniquesTest`, `MotionTest`, `TerrainTest`, `PaperObstructionTest` |
| 파티클, 타격감, HUD, 아이콘 | [화면과 소리](gameplay.md) | `EffectsTest`, `ShotSightTest`, `ArrowVisualsTest`, `CooldownHudTest`, `IconPackTest` |
| 저장 설정, 복구, 경기 통계 | [상태의 소유자](architecture.md), `Settings`, `PlayerState`, `Reports` | `StorageTest`, `PaperTest` |
| 빌드, GitHub Actions, 설치 | [릴리즈와 배포](release.md) | `deploy/tests`, `deploy.check_build` |

## 제보를 받고 변경을 검증하기까지

1. `git status --short --branch`로 작업 상태를 확인한다. 모드, 증강 조합, 호스트 설정, 발동 시점, 관찰자 중 재현에 필요한 조건을 적는다. 사용자 결정과 제안을 구분하고, 구현 결과를 바꿀 모호한 조건이나 팀 합의 사항은 먼저 확인한다.
2. 입력부터 판정, 플레이어가 보는 결과까지 따라간다. 바꾸기 전에 같은 규칙의 다른 호출자, 관련 API, 기존 저장값과 이전 절차를 확인한다. 버그는 재현 테스트를, 리팩토링은 현재 동작을 보존하는 테스트를 먼저 작성한다.
3. 규칙을 소유한 곳을 수정한다. 정상 조건, 경계값, 충돌하는 조합을 확인한다. 시간 조건은 만료 직전과 만료 틱을 비교한다. 무관한 플레이어의 동작이 바뀌지 않았는지도 본다.
4. 변경 후 새 파일을 포함해 같은 경로의 영향을 다시 검토한다. 바뀐 점, 실행한 검사, 모의 환경에서만 본 동작, 미확인 사항을 구분한다. 로컬 빌드, 릴리즈 게시, 운영 반영은 각각 따로 보고한다.

수정 중에는 관련 테스트부터 실행한다. 검 직격과 부활을 변경했다면 아래 두 테스트로 시작한다.

```sh
./gradlew test --tests '*HitResolutionTest' --tests '*FighterLifecycleTest'
```

빌드를 전달하기 전에는 [CI 검사](../../.github/workflows/release.yml)를 로컬에서 실행한다.

```sh
python3 -m unittest discover -s deploy/tests
./gradlew --no-daemon clean build
python3 -m deploy.check_build
git diff --check
git status --short
```

가이드만 수정했다면 `./gradlew verifyReference`를 실행하고 바뀐 링크를 확인한다. 단위 테스트는 패킷과 타이머까지 확인할 수 있다. 실제 키 입력, 소리, 1인칭 시야, 재접속은 격리한 Paper 환경에서 검증한다. 운영 서버에서 실험하지 않는다.

## 독자에 맞춰 쓰기

- README, 가이드, 표, 그림, 아이콘 미리보기, 예시, 패치 노트, 릴리즈에는 **증강 이름**을 쓴다. 과거 패치에는 당시 이름을 사용한다. `S02`, `G01` 같은 코드는 내부 자료와 구현, 기계가 읽는 키에만 남긴다. 이름 옆 괄호에도 붙이지 않는다.
- 플레이어가 확인할 수 있는 변화부터 쓴다. 예를 들어 “되감는 활시위와 폭죽 전문가를 함께 쓰면 이미 터진 폭죽은 파편으로 돌아옵니다.” 연습 명령은 `/ab give 되감는활시위`처럼 한글 이름을 붙여 쓴다. 설정 예시에서는 주석에 적힌 이름으로 항목을 찾게 하고 수정할 값만 보여준다.
- [영문 README](../../README.md)와 [한국어 README](../../README.ko.md), [영문 가이드](../../docs/README.md)와 [한국어 가이드](../../docs/ko/README.md)의 내용을 맞춘다. 의존성이나 작업 절차가 바뀌면 이 지침도 두 언어로 갱신한다.
- 공개 가이드에는 제품에 필요한 내용만 적는다. 결정사항, 작업 기록, 조사 자료와 운영 데이터는 사용자가 지정한 개인 보관함에 둔다. 결정 내용, 배경, 위험, 팀 확인 사항, 최종 판단과 확인 시점을 구분해 기록한다. 개인 경로, 서버 주소, 플레이어 기록, 인증정보를 커밋하지 않는다.

## 협업 원칙

기존 작업과 원 기여자 정보를 보존한다. 커밋을 요청받으면 이 프로젝트의 개인 서명 계정과 영어 Conventional Commits 제목을 사용한다. 리뷰는 게시 권한이 확인된 범위에서만 공개한다. 검토 요청만으로 다른 저장소에 댓글·PR·이슈를 올리지 않는다. 승인된 백엔드·인프라 PR에는 `사용자 결정사항` 항목을 두고 확정된 판단과 제안을 구분한다. 확정 사항이 없다면 `확인된 사용자 결정사항 없음`으로 쓴다.

환경변수를 새로 추가하기 전에는 이름, 목적, 추가 위치, 적용 환경을 알리고 명시적 승인을 받는다. 배포의 영향과 시점은 [릴리즈와 배포](release.md) 절차를 따른다.
