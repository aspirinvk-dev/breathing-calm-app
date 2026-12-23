# 호흡명상 (Breathing Meditation)

상황별 호흡 명상을 소리 안내로 눈 감고 따라 하는 안드로이드 앱.

## 빌드

GitHub Actions가 `main` 브랜치 푸시 시 자동으로 AAB/APK를 빌드합니다.

### GitHub Secrets 설정 필요

| Secret 이름 | 설명 |
|---|---|
| `UPLOAD_KEYSTORE_B64` | upload-key.jks를 base64 인코딩한 값 |
| `KEYSTORE_PASSWORD` | 키스토어 비밀번호 |
| `KEY_PASSWORD` | 키 비밀번호 |

### 빌드 결과

Actions 완료 후 Artifacts에서 다운로드:
- `breath-aab` — Play Console 업로드용 AAB
- `breath-apk` — 테스트용 APK

## 패키지 정보

- Package: `com.jkim.breathmeditation`
- Min SDK: 24 (Android 7.0)
- Target SDK: 36
- Version: 1.0.0 (code 1)
