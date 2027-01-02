# AGENTS.md

AI 코딩 도구가 이 레포에서 작업할 때 따르는 규칙입니다. 자세한 내용은 팀 노션 BE 컨벤션을 기준으로 합니다.

## 프로젝트

- Petmily: 가족이 함께 반려동물 돌봄을 나누는 PWA의 백엔드
- Java 21, Spring Boot 3.5.x, Gradle, MySQL 8, Spring Data JPA
- Spring Security + OAuth2(구글·카카오) + JWT, Swagger(springdoc-openapi)

## 패키지 구조

```
com.petmily
├── global/            공통 응답(response), 예외(exception), 인증(auth), 설정(config)
└── domain/
    ├── member/ family/ pet/ notification/   (A 담당)
    ├── availability/ carerequest/            (B 담당)
    └── care/ petnews/                        (C 담당)
```

- 각 도메인 안은 `controller` / `service` / `repository` / `entity` / `dto`로 나눈다.
- 계층 순서: Controller → Service → Repository → Entity.
- Controller는 Entity를 그대로 반환하지 않고 DTO로 바꿔서 반환한다.
- 다른 도메인의 데이터는 그 도메인의 Service 메서드로 가져온다. 다른 도메인의 Repository를 직접 주입해서 쓰지 않는다.
- 다른 담당자의 테이블(Entity) 구조는 바꾸지 않는다. 필요하면 변경을 제안만 한다.

## 코드 스타일

- 클래스 PascalCase, 메서드·변수 camelCase, 상수 UPPER_SNAKE_CASE, DB 테이블·컬럼 snake_case.
- DTO 이름은 `XxxRequest` / `XxxResponse`. 가능하면 `record`로 만든다.
- 입력 검증은 DTO에 `@NotNull`, `@Size` 등을 붙이고 Controller에서 `@Valid`로 한다.
- Entity에 `@Setter`를 쓰지 않는다. 값 변경은 의미 있는 메서드로 한다 (예: `care.complete()`).
- 와일드카드 import(`import java.util.*`)를 쓰지 않는다.
- 들여쓰기 4칸.

## API 규칙

- URL은 `/api/v1/` + 복수형 명사 + kebab-case (예: `/api/v1/care-requests`).
- 동작은 HTTP 메서드로 표현한다. 상태만 바꾸는 동작은 `/accept`, `/reject`처럼 허용한다.
- 모든 응답은 `global/response`의 공통 응답 객체로 감싼다. 실패 시에도 같은 구조를 유지한다.
- 예외는 도메인별 에러 코드 enum으로 정의하고, 서비스에서는 공통 예외를 던진다. 응답 변환은 `GlobalExceptionHandler`가 한다.
- 사람을 가리키는 FK는 `family_member_id`(역할이 있으면 `assignee_id`, `requester_id`, `author_id`), 계정 단위만 `member_id`를 쓴다. 모든 PK는 `id`.
- 날짜·시각은 ISO 형식, 시간대는 Asia/Seoul 기준으로 처리한다.

## 로컬 실행·테스트

- `docker compose up -d`로 로컬 MySQL을 띄우고, 기본 프로필 `local`로 실행한다.
- local 프로필에서는 요청 헤더 `X-Member-Id`로 로그인한 회원을 지정할 수 있다.
- 새 API는 Swagger(`/swagger-ui/index.html`)에서 직접 실행해 확인한다.

## Git

- 브랜치: `feat/#이슈번호-기능명`, `fix/#이슈번호-내용`, `refactor/#이슈번호-내용`. develop에서 만들고 develop으로 PR.
- 커밋: `타입: 한 줄 설명 (#이슈번호)`. 타입은 feat, fix, refactor, docs, chore, test.
- PR은 템플릿을 채우고, 무엇을 왜 바꿨는지와 AI가 만든 부분의 구조를 설명한다.

## 하지 말 것

- 비밀값(DB 비밀번호, JWT 키, OAuth 시크릿, AWS 키)을 코드나 설정 파일에 직접 쓰지 않는다. 환경변수(`${...}`)로만 읽는다.
- `.env`, `*.pem`, 키 파일을 커밋하지 않는다.
- 요청받지 않은 파일이나 다른 도메인의 코드를 함께 수정하지 않는다.
- 이해하지 못한 코드를 그대로 커밋하지 않는다.
