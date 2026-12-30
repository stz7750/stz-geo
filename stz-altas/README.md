
------------------------------------------------------------------------------------
귀하가 프로젝트를 사용하기 위한 설명입니다.
프로젝트 설치 방법과 디렉토리 구조를 설명합니다.
------------------------------------------------------------------------------------
## 프로젝트 설치 방법
귀하의 프로젝트를 사용하는 방식을 설명합니다.

먼저 **Node.js 22.14** 버전 사용을 권장합니다.

현재 [package.json](package.json)에는 Node.js 버전을 강제하는 설정은 없습니다.

우리는 **yarn**을 사용합니다.

**[Yarn](package.json) 4.16.0**으로 고정되어 있습니다. Corepack이 설치된 환경에서 `corepack enable`을 실행하면 프로젝트에 지정된 Yarn 버전을 사용할 수 있습니다.


이 두가지의 설치를 마치셨다면 

```
yarn install 
```

을 실행하여 로컬에 종속을 설치합니다. 이것은 **package.json**에 정의되어있는 종속을 설치하기 위한 과정입니다.

설치 완료를 하셨다면, 당신에게는 옵션이 생깁니다.

귀하의 개발환경에서 **prettier** 옵션을 활성화 시키세요 그것은 당신의 코드를 편안하게 만듭니다. 

패키지 매니저는 **Yarn 4.16.0**으로 이미 지정되어 있습니다. 의존성을 처음 설치하거나 `package.json` 또는 `yarn.lock`이 변경되었을 때 `yarn install`을 실행하십쇼.


## 프로젝트 구조
- [assets](/src/assets) : 이미지, 폰트 등 
- [components](/src/components) : 공통 사용 ui 및 전체 화면 레이아웃 등
- [hooks](/src/hooks) : React Custom hooks
- [pages](/src/pages) : 사용자 페이지
- [routes](/src/routes) : 페이지 라우터 지정. 현재 `/` 경로에서 지도 페이지, `/batch-history`에서 배치 이력 페이지를 표시하며, profile에 따른 분기는 아직 구현되어 있지 않습니다.
- [services](/src/services) : API 연동 코드 (주소 검색: `GET /geo/address`, `search`·`page`·`size` 전달) 
- [store](/src/store) : Zustand 전역 상태 관리 코드 (`map/useMapStore.js`에서 지도 객체 공유)
- [utils](/src/utils) : ts 또는 js helper method 

새로운 도메인 기능을 추가할 때는 assets, hooks, utils를 제외한 디렉토리를 도메인별로 나누십쇼. 공통 UI와 전체 화면 레이아웃은 components/ui, components/layout에 둡니다.

### example
```
services
└─ auth - authApi.js
└─ master - tagApi.js
```

## 프로젝트 실행 방법

프로젝트 루트의 `.env`에 `VITE_BASE_API`, `VITE_BASE_MAP`, `VITE_BASE_SATELITE_MAP`을 설정한 뒤 개발 서버를 실행합니다. `.env`는 Git에 커밋하지 않으며, `VITE_` 값은 브라우저에 공개되므로 비밀정보를 넣지 마십쇼.

```
yarn start
```

프로젝트를 빌드합니다.

```
yarn build
```

빌드된 결과물을 미리 확인합니다.

```
yarn preview
```

## 패키지 매니저

이 프로젝트는 **Yarn 4.16.0**을 사용합니다.

종속 설치는 아래 명령어를 사용합니다.

```
yarn install
```

새로운 종속을 추가할 때는 아래 명령어를 사용합니다.

```
yarn add package-name
```

개발용 종속을 추가할 때는 아래 명령어를 사용합니다.

```
yarn add -D package-name
```

## 주의사항

**package-lock.json** 파일을 생성하지 마십쇼. 그것은 우리를 괴롭게 합니다.

종속 변경 후에는 **yarn.lock** 파일이 함께 변경되는지 확인하십쇼.

커밋 전에는 아래 명령어로 빌드가 되는지 확인하십쇼.

```
yarn build
```


## 마지막으로

귀하의 멋진 프론트엔드 개발을 응원합니다.

![개발의신](https://stz-nas.myqnapcloud.com/assets/images/mainIcon.svg)

## 배치 이력 조회

지도 화면의 **배치 이력** 버튼 또는 `/gis/batch-history`로 접근합니다. `GET /common/btch`에 선택한 `type`, `status`를 전달하고 최신 반환 시각순으로 표시합니다. 목록은 브라우저에서 20건씩 나누어 표시하며 API는 전체 조회 결과를 반환합니다. `RETURNED`는 메서드 정상 반환이며 Job 완료를 의미하지 않습니다.
