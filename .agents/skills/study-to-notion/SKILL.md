---
name: study-to-notion
description: >-
  IntelliJ 학습 프로젝트에서 작성한 코드와 설명을 읽어 '내 학습 코드 & 설명 정리 + AI 보충 정리'
  형식으로 초안을 만들고, 사용자 확인 후 Notion(국비 워크스페이스)에 저장하고 GitHub에 커밋·푸시하는
  워크플로입니다. 사용자가 "오늘 공부한 거 정리해줘", "노션에 올려줘", "인텔리제이 학습 정리",
  "공부 내용 저장해줘", "저장 위치 바꿔줘" 등을 요청할 때 사용합니다.
---

# IntelliJ → Notion & GitHub 학습 자동 정리 워크플로

인텔리제이가 켜져 있든 꺼져 있든 로컬 프로젝트 폴더의 파일을 직접 읽어 학습 내용을 정리하고,
사용자의 확인을 받은 뒤 Notion 업로드와 GitHub 백업을 수행합니다.

## 1. 설정 확인 및 변경

- 워크스페이스 루트의 [study-config.json](../../../study-config.json)을 읽습니다.
- 사용자가 **인텔리제이 프로젝트 경로**, **기본 Notion 저장 위치**, 또는 **GitHub 저장소 주소**를
  변경해 달라고 요청하면 `study-config.json`을 즉시 업데이트하고 결과를 안내합니다.
- `intellijProjectPath`가 비어 있으면 사용자에게 인텔리제이 학습 프로젝트 폴더 경로를 물어보고
  `study-config.json`에 저장한 뒤 진행합니다.

## 2. 최근 학습 파일 스캔

- [scan-study-files.ps1](./scripts/scan-study-files.ps1)을 실행해 오늘(또는 사용자가 지정한 기간)
  생성·수정된 코드 및 메모 파일(`.java`, `.kt`, `.jsp`, `.html`, `.css`, `.js`, `.sql`, `.xml`, `.yml`, `.properties`, `.md`, `.txt`)을 찾습니다.
- Git 저장소라면 `git status --short`와 최근 변경사항도 함께 확인합니다.
- 대상 파일들을 읽고 핵심 코드, 사용자 주석/메모, 학습 주제를 파악합니다.

## 3. 과목 분류 및 저장 위치 추천

- `study-config.json`의 `subjectPages` 매핑을 참고해 코드 내용에 가장 알맞은 Notion 과목 페이지를 추천합니다.
  - 예: Spring Boot 어노테이션/컨트롤러 → `SpringBoot`, 서블릿/URL 매핑 → `servlet`, JSP/EL → `JSP`, JDBC/SQL → `JDBC` 또는 `데이터베이스`, 순수 자바 → `자바`.
- 제목은 기본 형식 `YY.MM.DD 필기(핵심 주제)`를 사용합니다. (예: `26.12.24 필기(SpringBoot Controller, DI)`)
- 사용자가 별도의 저장 위치를 지정하면 그 위치를 우선 적용합니다.

## 4. 미리보기 초안 제시 (필수 확인 단계)

Notion에 바로 올리지 않고, 먼저 채팅창에 아래 4가지를 깔끔하게 보여줍니다:

1. **저장 예정 위치 및 제목**: `국비 필기 > {과목} > {제목}`
2. **Part 1. 내가 작성한 코드 & 설명 정리**:
   - 학습한 파일별 핵심 코드 블록(언어 태그 포함)
   - 사용자가 코드 주석이나 메모에 적은 설명을 보기 좋게 구조화
3. **Part 2. AI 보충 정리**:
   - 핵심 개념 및 동작 원리 요약
   - 자주 하는 실수 / 주의사항 (Callout 활용)
   - 복습 체크포인트 (2~4개의 핵심 질문)
4. **GitHub 백업 예정 파일 목록** (GitHub 연동이 설정된 경우)

그다음 사용자에게 **"이대로 Notion에 저장하고 GitHub에 올릴까요? (저장 위치나 내용을 바꾸고 싶으시면 말씀해 주세요)"**라고 확인을 받습니다.

## 5. 승인 후 Notion 저장 & GitHub 푸시

사용자가 승인하면 아래 두 작업을 실행합니다:

1. **Notion 업로드**:
   - `notion://docs/notion-flavored-markdown-spec` 규격을 지켜 `notion-create-pages`로 지정된 과목 페이지(`parent: { type: "page_id", page_id: "<과목 pageId>" }`) 아래에 페이지를 생성합니다.
   - 같은 날짜·같은 주제의 페이지가 이미 있다면 새로 만들지 말고 업데이트할지 물어보거나 기존 페이지를 보완합니다.
2. **GitHub 자동 백업** (`githubAutoPush`가 `true`이고 원격 저장소 `origin`이 연결된 경우):
   - 대상 프로젝트 폴더에서 `git add -A`, `git commit -m "study(YY.MM.DD): <핵심 주제>"`, `git push origin HEAD`를 실행합니다.
   - 푸시에 인증/네트워크가 필요하면 안내하고 진행합니다.

## 6. 완료 보고

- 생성/업데이트된 **Notion 페이지 링크**
- **GitHub 커밋 메시지 및 푸시 결과** (연동된 경우)
을 간결하게 보고합니다.
