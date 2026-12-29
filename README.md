# Camera

Ứng dụng máy ảnh tên **Camera**, gói `com.dart.camera`, viết bằng
**Dart × Flutter** cho phần giao diện, **Kotlin** cho phần máy ảnh gốc trên
Android và **Swift** cho phần máy ảnh gốc trên iOS. Giao diện kính lỏng
(liquid glass) hiệu ứng nước: panel kính bo cong làm mờ thật, bong bóng
kính trượt bằng lò xo trên thanh chế độ, kéo ngang theo ngón tay thả ra
hút vào mục gần nhất, nút kính phình nhẹ khi ấn.

> Phiên bản hiện tại: **0.1.2+3**. Phần Android Kotlin/CameraX đã có đầy
> đủ trong `android/`; phần iOS Swift nằm trong `ios/Runner/`. Máy phát
> triển này **chưa có Flutter SDK trong PATH**, nên chưa chạy
> `flutter analyze`, chưa build APK/IPA và chưa chạy thử trên máy thật.
> Tài liệu này không tuyên bố ứng dụng đã build hoặc đã chạy thật.
> Build release local/preview dùng khóa debug; workflow production yêu cầu
> khóa ký production do chủ ứng dụng tự giữ và tự nhập, thiếu khóa sẽ dừng.

## Tính năng

- Chế độ chụp: **Ban đêm / Chân dung / Ảnh / Video / Quét QR** trên thanh
  chế độ kính lỏng ở đáy màn hình.
- Đèn flash: tắt / tự động / bật / sáng liên tục (torch).
- Hẹn giờ chụp 0 / 3 / 10 giây, có đếm ngược trên màn hình, bấm lại nút
  chụp để huỷ.
- Phóng to 1x / 1.5x / 2x / 3x (ánh xạ sang thang phóng to tuyến tính
  0..1 của ống kính đang dùng).
- Chạm vào khung hình để lấy nét, có vòng lấy nét tại điểm chạm.
- Lưới căn khung chia ba, bật/tắt được.
- Độ phân giải video chọn trong bảng cài đặt, **chỉ liệt kê các mức máy
  thật sự hỗ trợ**, kèm kích thước thật (ví dụ `1080p · 1920×1080`).
- HDR chọn trong bảng cài đặt, **chỉ liệt kê các chế độ máy hỗ trợ**
  (`sdr` / `hdr` / `hdr10`).
- Định dạng ảnh: JPG / PNG / WEBP. Định dạng video: MP4.
- Thư viện trong app: nút ảnh thu nhỏ, dải thư viện cuộn ngang, xem ảnh
  toàn màn hình (phóng to hai ngón tay), video mở bằng trình phát của
  hệ thống.
- Quét QR: khung ngắm bốn góc, thẻ kết quả hiện nội dung và sao chép được.
- Đổi camera trước/sau, nút chụp kính lớn (đỏ khi quay video, hiện thời
  gian quay), trạng thái chưa cấp quyền có nút xin quyền, lỗi từ phần gốc
  hiện thông báo tiếng Việt.

## Không tính năng giả, không nhãn giả

Mọi tính năng đều kiểm tra khả năng thật của máy do phần gốc báo lên
(`getCapabilities`):

- Máy không hỗ trợ Ban đêm / Chân dung / Quét QR thì mục đó trên thanh
  chế độ hiện mờ; chạm vào sẽ báo rõ máy không hỗ trợ, không chụp giả.
- Máy không có đèn flash thì nút flash hiện mờ và báo rõ khi chạm.
- Máy chỉ có một ống kính thì nút đổi camera hiện mờ và báo rõ thiếu
  camera trước hay camera sau.
- Độ phân giải video và HDR chỉ hiện đúng danh sách máy hỗ trợ; máy
  không hỗ trợ HDR thì ghi rõ chỉ có chế độ thường (SDR), không hiện
  lựa chọn HDR giả.
- Nhãn phóng to 1x–3x là các mốc trên thang tuyến tính của ống kính,
  không tuyên bố hệ số quang học mà ống kính không có.

## Kiến trúc

```
lib/
  main.dart                    Điểm vào ứng dụng, chủ đề tối
  camera/
    camera_bridge.dart         Cầu nối kênh nền tảng + mô hình dữ liệu
  widgets/
    liquid_glass.dart          Panel kính, nút kính, thanh chế độ kính lỏng
  screens/
    camera_screen.dart         Màn hình máy ảnh chính
test/
  widget_test.dart             Kiểm thử giao diện kính lỏng (không cần máy thật)
android/                       Phần gốc Kotlin/CameraX (Android)
  app/src/main/kotlin/com/dart/camera/
    MainActivity.kt            Điểm vào Android, xin quyền hệ thống
    CameraPlugin.kt            Kênh nền tảng Dart <-> Kotlin
    CameraEngine.kt            CameraX: xem trước/chụp/quay/QR/HDR
    CameraPreviewView.kt       PlatformView xem trước CameraX
    MediaService.kt            MediaStore: lưu/đọc/mở ảnh và video
ios/                           Phần gốc Swift (iOS)
```

Phần Dart **không dùng plugin máy ảnh bên ngoài**: chỉ dùng Flutter SDK.
Toàn bộ việc chụp/quay/quét do phần gốc Kotlin/Swift làm, Dart điều khiển
qua hợp đồng kênh nền tảng sau:

| Kênh | Tên |
| --- | --- |
| MethodChannel | `com.dart.camera/camera` |
| EventChannel | `com.dart.camera/camera/events` |
| PlatformView xem trước | `com.dart.camera/preview` |

Các phương thức chính: `getCapabilities`, `requestPermissions`,
`setLensFacing`, `setMode`, `setFlashMode`, `setZoom`, `setVideoQuality`,
`setHdrMode`, `focusAt`, `takePhoto`, `startRecording`, `stopRecording`,
`getRecentMedia`, `openMedia`. Sự kiện gửi lên Dart: `qr` (nội dung mã
quét được), `capabilities` (khả năng máy thay đổi), `error` (lỗi).
Dữ liệu nhận từ phần gốc được phân tích phòng thủ: thiếu trường hoặc sai
kiểu thì rơi về mặc định an toàn thay vì làm sập ứng dụng.

Giao diện kính lỏng dùng `BackdropFilter` với `ImageFilter.blur` thật,
nền bán trong, viền sáng, vệt highlight ở mép trên và bóng đổ mềm.
Bong bóng chế độ trượt bằng lò xo (độ cứng khoảng 260, giảm chấn khoảng
21), kéo giãn ngang khoảng 1.16 khi bắt đầu trượt, phình 1.07 khi kéo
và 1.09 khi ấn, kéo ngang theo ngón tay rồi thả hút vào mục gần nhất;
kéo tới mục máy không hỗ trợ thì bong bóng hút về chỗ cũ và báo lý do.

## Cách build

Cần cài Flutter SDK (Dart `>=3.4.0 <4.0.0`) trước. Sau khi cài:

```sh
flutter pub get
flutter analyze
flutter test
```

### Android

```sh
flutter build apk --release
flutter build appbundle --release
```

Android đóng gói đủ 4 chip **armeabi-v7a, arm64-v8a, x86, x86_64** kèm
APK universal bằng Gradle ABI splits; production có thêm AAB. Lưu ý
Flutter không còn engine `android-x86`, nên APK x86 phải được kiểm chứng
riêng trên giả lập/máy x86 trước khi coi là chạy được, không tuyên bố
chạy thật chỉ vì Gradle tạo được file. Bản release bật
`isMinifyEnabled = true` (tương đương `minifyEnabled = true`, R8),
`isShrinkResources = true` (tương đương `shrinkResources = true`), kèm
`proguard-android-optimize.txt` và `android/app/proguard-rules.pro`.
Bản debug cũng xuất đủ 4 chip + universal. Cài thử lên máy thật bằng
`flutter install` hoặc chép tệp APK trong
`build/app/outputs/flutter-apk/` sang máy.

### iOS

Cần máy **macOS** có cài **Xcode** (Apple không cho build iOS trên
Windows/Linux):

```sh
flutter build ios --release
```

Sau đó mở `ios/Runner.xcworkspace` bằng Xcode để ký bằng tài khoản nhà
phát triển của chủ ứng dụng và cài lên iPhone thật (máy ảnh không chạy
được trên trình giả lập).

## Workflow build 5 dịch vụ × 3 môi trường

Tất cả workflow chỉ chạy tay, không tự build khi push. Android cả ba môi
trường đều xuất APK **armeabi-v7a, arm64-v8a, x86, x86_64** kèm universal.
Production Android thêm AAB, release có shrink/ProGuard/R8 và ký khoá
production; thiếu khoá thì dừng rõ ràng, không ký debug rồi gọi là
production. Preview Android là APK release có shrink/ProGuard/R8, ký
debug/test và ghi rõ không phải khoá production. Development Android là
APK debug, không minify/R8. iOS production/preview chỉ tạo IPA khi có
chứng chỉ/profile thật của chủ ứng dụng; development là bản simulator
debug không ký. Artifact không gồm `mapping.txt`. Version là `0.1.2+3`
trong `pubspec.yaml`; workflow không tự tăng version.

Riêng **GitHub Actions** tự đăng file vào mục **Releases** của
`hngduongg/Camera` sau khi Android build thành công: production là release
chính với tag `v0.1.2-build.3-production`, preview là prerelease tag
`v0.1.2-build.3-preview`, development là prerelease tag
`v0.1.2-build.3-development`. Mỗi release đính APK 4 chip + universal,
production đính thêm AAB; IPA/file simulator iOS chỉ đính khi job iOS tạo
được file thật, thiếu credential thì job iOS dừng rõ và không có file iOS
giả. Job đăng release dùng `GITHUB_TOKEN` tự cấp với quyền
`contents: write` chỉ ở job đó. Codemagic, Appcircle, CircleCI và Expo
xuất artifact đủ 4 chip + universal trong chính dịch vụ đó, không dùng
token GitHub bịa để đăng chéo.

| Dịch vụ | Production | Preview | Development | Cách chạy tay |
| --- | --- | --- | --- | --- |
| GitHub Actions | `.github/workflows/production.yml` | `.github/workflows/preview.yml` | `.github/workflows/development.yml` | Actions → chọn workflow → Run workflow; build xong tự đăng GitHub Release/prerelease. Bản sửa 0.1.2+3 đang ở local, chưa push; khi push cần quyền `workflows`. |
| Codemagic | workflow `production` trong `codemagic.yaml` | workflow `preview` | workflow `development` | Start new build → chọn đúng workflow. Không khai báo `triggering`, nên không tự chạy khi push. Máy `mac_mini_m2`. |
| Appcircle | `appcircle/android-production.yml`, `appcircle/ios-production.yml` | `appcircle/android-preview.yml`, `appcircle/ios-preview.yml` | `appcircle/android-development.yml`, `appcircle/ios-development.yml` | Upload từng YAML vào đúng Build profile Android/iOS và workflow môi trường tương ứng, tắt auto trigger, rồi bấm Start Build. Appcircle không tự đọc file trong repo. |
| CircleCI | workflow `production` trong `.circleci/config.yml` | workflow `preview` | workflow `development` | Trigger Pipeline, đặt parameter `environment` đúng môi trường; mặc định `none` nên push không build. Production còn phải duyệt approval. Đây là tài khoản email/tổ chức The First Collection để dành, dùng từ tốn. |
| Expo Workflows | `.eas/workflows/production.yml` | `.eas/workflows/preview.yml` | `.eas/workflows/development.yml` | Chạy tay trên Expo hoặc `eas workflow:run`. Android dùng `builder: gradle`, iOS dùng `builder: xcode`; `auto_increment: false`. Cần tạo/liên kết project trên expo.dev trước. |

### Secret/credential Hoàng tự nhập trên từng dịch vụ

Không có giá trị khoá, project ID, team ID, alias hay mật khẩu thật trong
repo. Các tên dưới đây là chỗ Hoàng tự nhập trên dịch vụ:

- **GitHub Actions / CircleCI Android production:**
  `CAMERA_ANDROID_KEYSTORE_BASE64`,
  `CAMERA_ANDROID_KEYSTORE_PASSWORD`, `CAMERA_ANDROID_KEY_ALIAS`,
  `CAMERA_ANDROID_KEY_PASSWORD`. CircleCI đặt trong context
  `camera-production`.
- **GitHub Actions / CircleCI iOS:** `CAMERA_IOS_TEAM_ID` và theo môi
  trường `CAMERA_IOS_PRODUCTION_CERTIFICATE_BASE64`,
  `CAMERA_IOS_PRODUCTION_CERTIFICATE_PASSWORD`,
  `CAMERA_IOS_PRODUCTION_PROVISIONING_PROFILE_BASE64`,
  `CAMERA_IOS_PRODUCTION_PROVISIONING_PROFILE_NAME` hoặc bộ
  `CAMERA_IOS_PREVIEW_*` tương ứng. CircleCI preview dùng context
  `camera-preview`.
- **Codemagic:** tạo Android keystore reference
  `camera_production_keystore`; nhập iOS signing identity cho bundle
  `com.dart.camera` với distribution type App Store cho production và
  Ad Hoc cho preview.
- **Appcircle:** nhập bốn biến Android production ở trên vào Environment
  Variables của profile Android; nhập chứng chỉ/profile iOS vào Signing
  Identities và biến `CAMERA_IOS_TEAM_ID` cho profile iOS.
- **Expo:** tạo/liên kết project trên expo.dev, nhập Android keystore và
  iOS distribution certificate/provisioning profile cho
  `com.dart.camera` trong Credentials. Production Android/iOS và preview
  iOS dùng credential đã lưu; preview Android ký debug, development
  Android debug, development iOS simulator không cần credential.

Trạng thái hiện tại: bản 0.1.1+2 đã push lên `hngduongg/Camera`; bản sửa
0.1.2+3 (4 chip + universal + GitHub Releases) đang ở local, **chưa push,
chưa trigger build cloud, chưa tốn credit/quota và chưa build thật** trên
bất kỳ dịch vụ nào.

## Giới hạn đã biết

- Máy phát triển hiện tại chưa có Flutter SDK trong PATH: chưa
  `flutter analyze`, chưa build, chưa chạy máy thật. Cấu hình
  shrink/ProGuard/R8 đã bật trong Gradle release nhưng chưa được chứng
  minh bằng một lần build release thật. Cần kiểm chứng trên máy Android
  thật và iPhone thật trước khi coi là dùng được.
- `ios/Runner/GeneratedPluginRegistrant.h/.m` là khung đăng ký plugin do
  Flutter sinh/bắt buộc cho iOS, không phải code ứng dụng cũ; giữ nguyên
  để không phá build iOS. `ios/Flutter/Generated.xcconfig` cũng là tệp
  Flutter sinh lại khi build.
- Build release local/preview dùng khóa debug; khóa ký production do chủ
  ứng dụng tự tạo, tự giữ và tự nhập qua secret/credential của dịch vụ,
  không nằm trong kho mã nguồn.
- Chất lượng Ban đêm/Chân dung/HDR phụ thuộc phần gốc và phần cứng từng
  máy; máy không hỗ trợ thì ứng dụng báo rõ thay vì giả lập.
- Video phát bằng trình phát của hệ thống, chưa có trình phát nhúng
  trong ứng dụng.
