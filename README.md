# 🐾 Petmily Backend

> 가족이 함께 반려동물 돌봄을 나누고, 빈 시간 없이 이어 가도록 돕는 PWA 서비스의 백엔드

UMC 11기 Product Engineering 프로젝트입니다.

## 핵심 기능

- **가족 공유**: 소셜 로그인, 6자리 초대 코드로 가족 참여, 반려동물 1마리 공유
- **가능 시간**: 기본 주간 시간표와 날짜별 가능 시간 등록
- **돌봄 관리**: 돌봄 등록·반복, 오늘의 돌봄, 완료 처리
- **공백 방지**: 홈 대시보드에서 돌봄 공백·재조율 필요 상태 표시, 담당자 추천과 담당 요청
- **소식·기록**: 돌봄 완료 후 사진·태그·한마디 소식, 다음 담당자에게 전달, 기록 피드
- **알림**: 담당 요청·공백·미완료·소식 알림, 웹 푸시

## 역할 분담

| 담당 | 이름 | 맡는 기능 |
| --- | --- | --- |
| A · 공통 기반 | 정연서 | 로그인·가입, 가족·초대 코드, 반려동물, 알림·웹 푸시, 마이페이지, 프로젝트 기본 세팅 |
| B · 시간과 조율 | 임유정 | 가능 시간, 홈 대시보드, 돌봄 상태 판단, 완료 처리, 담당자 추천·요청 |
| C · 돌봄과 기록 | 고경민 | 돌봄 등록·반복, 오늘의 돌봄, 소식·기록, 사진 업로드, 배포 |

## 기술 스택

| 구분 | 사용 |
| --- | --- |
| Language / Framework | Java 21, Spring Boot 3.5.x |
| Database | MySQL 8, Spring Data JPA |
| Build | Gradle |
| Auth | Spring Security, OAuth2 (Google·Kakao), JWT |
| API Docs | Swagger (springdoc-openapi) |
| Infra | AWS EC2, RDS, S3 |

## 폴더 구조

```
src/main/java/com/petmily
├── global/             # 공통 응답(response), 예외(exception), 인증(auth), 설정(config)
└── domain/
    ├── member/         # 회원
    ├── family/         # 가족, 가족 구성원, 초대 코드
    ├── pet/            # 반려동물
    ├── notification/   # 알림, 푸시 구독
    ├── availability/   # 가능 시간
    ├── carerequest/    # 담당 요청, 추천
    ├── care/           # 돌봄
    └── petnews/        # 소식, 태그, 반응
```

각 도메인 안은 `controller` / `service` / `repository` / `entity` / `dto`로 나눕니다.

## 컨벤션

- 브랜치: `main`(배포) / `develop`(개발) / `feat/#이슈번호-기능명`, `fix/#이슈번호-내용`
- 커밋: `feat: 주간 가능 시간 저장 API (#12)` (feat·fix·refactor·docs·chore·test)
- PR: `develop` 대상, 1명 이상 승인 후 Squash and merge

자세한 내용은 팀 노션 BE 컨벤션 페이지를 참고하세요.
