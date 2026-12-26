# Gensokyo Radio Player (Samsung-style independent app)

이 프로젝트는 업로드된 Samsung Radio APK를 **참고용으로만** 사용해 새로 만든 독립 Android 앱의 시작 프로젝트입니다. 원본 APK의 코드, 서명, 리소스를 수정하거나 재배포하지 않습니다.

## 구현된 시작 기능
- Gensokyo Radio 스트림: 64kbps Opus, 128kbps MP3, 256kbps MP3
- Media3 ExoPlayer 기반 스트리밍
- MediaSessionService 기반 백그라운드 재생 및 시스템 미디어 알림/컨트롤
- 스트림에서 제공되는 ICY 메타데이터를 Media3가 전달하면 현재 곡 제목/아티스트 표시
- 간단한 Samsung FM 스타일의 어두운 라디오 화면과 품질 선택

## 빌드
1. Android Studio에서 이 폴더를 엽니다.
2. Android SDK Platform 36 및 JDK 17을 설치합니다.
3. Gradle 동기화를 실행합니다.
4. `app` 실행 또는 Build > Build APK(s)를 선택합니다.

패키지 ID: `net.gensokyoradio.player` (원본 Samsung Radio와 별개)

## 참고 / 제한
- Android 16(API 36) 대상으로 설정했지만 실제 기기 테스트 전에는 호환성을 보장할 수 없습니다.
- 곡 메타데이터는 스트림 제공 여부와 Media3의 ICY 메타데이터 파싱에 따라 표시됩니다. 메타데이터가 오지 않으면 기본 라벨을 표시합니다.
- 품질 전환 시 현재 스트림을 새 URL로 다시 연결합니다.
- FLAC(`/4`)는 멤버십 인증이 필요한 스트림이므로 기본 선택지에서 제외했습니다.
- Gensokyo Radio의 이용 안내에 따라 이 앱은 직접 스트림을 재생하며 재송출/중계 서버를 만들지 않습니다.
- 이 프로젝트는 Samsung 또는 Gensokyo Radio의 공식 앱이 아닙니다.


## Windows에서 실제 APK 만들기
1. Android Studio 최신 버전을 설치하고 Android SDK Platform 36을 설치합니다.
2. 이 프로젝트 폴더를 Android Studio에서 엽니다.
3. Gradle JDK를 17로 지정하고 Gradle Sync가 성공할 때까지 기다립니다.
4. 메뉴에서 **Build > Build Bundle(s) / APK(s) > Build APK(s)**를 선택합니다.
5. 성공하면 `app/build/outputs/apk/debug/app-debug.apk`가 생성됩니다.
6. 휴대폰으로 APK를 옮겨 설치합니다. 처음 설치 시 Android의 '알 수 없는 앱 설치' 허용이 필요할 수 있습니다.

명령줄 빌드는 Android Studio가 설치된 Windows PowerShell에서 프로젝트 폴더로 이동한 뒤 `gradle assembleDebug`를 실행할 수 있습니다(Gradle 명령이 PATH에 등록되어 있어야 합니다).


## PC 없이 GitHub Actions로 APK 빌드하기 (휴대폰만 사용)
1. GitHub에서 새 저장소(repository)를 만들고 이름을 `GensokyoRadioPlayer`로 지정합니다.
2. 이 ZIP을 풀어 나온 **프로젝트 안의 파일과 폴더 전체**를 저장소에 업로드합니다. `.github/workflows/android-apk.yml`도 반드시 포함해야 합니다.
3. GitHub 저장소의 **Actions** 탭을 엽니다.
4. 왼쪽에서 **Build Gensokyo Radio APK**를 선택하고 **Run workflow**를 누릅니다.
5. 실행이 끝나면 초록색 성공 표시가 있는 실행 항목을 열고 아래 **Artifacts**에서 `GensokyoRadio-debug-APK`를 다운로드합니다.
6. 다운로드한 ZIP을 휴대폰에서 압축 해제하고 `app-debug.apk`를 설치합니다.

빌드는 클라우드에서 실행되므로 휴대폰에 Android Studio, SDK 또는 Gradle을 설치할 필요가 없습니다. 첫 빌드에는 몇 분이 걸릴 수 있습니다.
