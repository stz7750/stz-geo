# Docker 실행

프로젝트 루트의 `.env`에 `VITE_BASE_API`, `VITE_BASE_MAP`,
`VITE_BASE_SATELITE_MAP`을 설정한 뒤 실행합니다.

```sh
docker compose up -d --build
```

접속 주소: http://localhost:8080

포트는 `.env`의 `APP_PORT=8080` 또는 실행 시 지정합니다.

```sh
APP_PORT=3000 docker compose up -d --build
docker compose logs -f frontend
docker compose down
```

Node 22와 package.json에 고정된 Yarn 4.16.0으로 빌드한 결과물을 Nginx로 제공합니다.
React Router의 직접 접속과 새로고침은 `index.html`로 처리합니다.
`/health`는 컨테이너 상태 확인 경로입니다.

`.env` 원본은 이미지에 복사하지 않고 Compose에서 지정한 VITE 변수만 빌드에 전달합니다.
VITE 변수는 브라우저 번들에 포함되므로 공개 가능한 값만 사용합니다.
값을 바꾸면 `docker compose up -d --build`로 다시 빌드해야 합니다.
컨테이너 실행 환경변수만 바꾸는 것으로는 이미 빌드된 프런트엔드가 변경되지 않습니다.
