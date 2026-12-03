# 진짜진짜 랜덤 스타팅 탭 (Cobbleverse 1.8.1 / Cobblemon 1.8.4 / Fabric 1.21.1)

## 동작
- 스타팅 선택 화면 맨 끝에 **"진짜진짜 랜덤"** 탭이 추가됩니다.
- 탭에는 **전체 포켓몬 중 랜덤 3마리**가 표시됩니다 (기본 스타팅 탭과 같은 UI).
- 3마리는 **플레이어가 처음 화면을 열 때 한 번만 뽑혀서 저장**됩니다. 탭을 닫고 다시 열어도, 서버를 재시작해도 그대로입니다.
- **플레이어마다 따로** 뽑습니다. (저장 위치: `월드폴더/data/cobbleverse_real_random_starter.json`)
- 서버(싱글플레이 포함)에만 설치하면 됩니다. 클라이언트는 설치 불필요.

## 설정 `config/cobbleverse_real_random_starter.json` (첫 실행 때 생성)
| 키 | 기본값 | 설명 |
|---|---|---|
| tabName | 진짜진짜 랜덤 | 탭 이름 |
| count | 3 | 보여줄 마리 수 |
| level | 5 | 스타팅 레벨 |
| heldItem | cobblemon:oran_berry | 지닌 도구 (빈 문자열이면 없음) |
| excludeSpecies | [] | 제외할 종, 예: ["mewtwo"] |
| excludeLabels | [] | 제외할 라벨, 예: ["legendary","mythical","ultra_beast","paradox"] |

특정 유저의 랜덤을 다시 뽑게 하려면 서버를 끄고 위 data json 에서 그 UUID 줄을 지우세요.

## 빌드
- 로컬: JDK 21 + Gradle 8.14 설치 후 `gradle build` → `build/libs/*.jar` (sources 아닌 것)
- 또는 이 폴더를 GitHub 저장소에 올리면 Actions 가 자동 빌드합니다 (Artifacts 에서 jar 다운로드).

## 설치
jar 를 서버 `mods/` 폴더에 넣으세요. (cobbleverse 의 fabric-language-kotlin, fabric-api 는 이미 포함됨)
