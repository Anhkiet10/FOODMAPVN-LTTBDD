<div align="center">

<img src="source/app/src/main/res/drawable-nodpi/logo_foodmap.png" alt="FoodMapVN" width="150" />

# FoodMapVN

![status](https://img.shields.io/badge/status-active-brightgreen)
![platform](https://img.shields.io/badge/platform-Android%207.0%2B-3DDC84?logo=android&logoColor=white)
![kotlin](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)
![firebase](https://img.shields.io/badge/Firebase-Auth%20%7C%20Firestore-FFCA28?logo=firebase&logoColor=black)
![map](https://img.shields.io/badge/map-MapLibre%20%2B%20OpenFreeMap-2667FF)

**Bản đồ đặc sản và quán ăn Việt Nam: tìm món ngon theo vùng, check-in tại quán, đánh giá có xác thực.**

[Tải APK](https://github.com/Anhkiet10/FOODMAPVN-LTTBDD/releases/latest/download/FoodMapVN.apk) ·
[Tính năng](#-tính-năng) ·
[Ảnh màn hình](#-ảnh-màn-hình) ·
[Cài đặt](#-cài-đặt-và-chạy) ·
[Kiến trúc](#-kiến-trúc)

</div>

---

## 📖 Giới thiệu

**FoodMapVN** là ứng dụng Android giúp người dùng khám phá **đặc sản** và **quán ăn** theo từng tỉnh, thành của Việt Nam.
Khác với các app review thông thường, FoodMapVN gắn đánh giá với **check-in bằng GPS** tại quán, tính **điểm uy tín** cho từng quán
và cho phép cộng đồng **đề xuất quán mới** để Admin kiểm duyệt.

Ứng dụng có 4 vai trò: **Khách**, **Người dùng**, **Doanh nghiệp** (chủ quán) và **Admin** (khu quản trị ngay trong app).

> Đồ án môn **Lập trình thiết bị di động**. Tài liệu đặc tả: [Tailieu/foodmapvn.pdf](Tailieu/foodmapvn.pdf). Dữ liệu mẫu gồm 34 tỉnh, thành; một số ảnh món ăn là **ảnh minh hoạ**.

## 📲 Tải và dùng thử

<table>
<tr>
<td width="200"><img src="source/docs/qr-download.png" alt="QR tải APK" width="180" /></td>
<td>

1. Quét mã QR hoặc bấm [**tải FoodMapVN.apk**](https://github.com/Anhkiet10/FOODMAPVN-LTTBDD/releases/latest/download/FoodMapVN.apk).
2. Mở file đã tải, cho phép **"Cài ứng dụng không rõ nguồn gốc"** khi máy hỏi.
3. Bấm **Cài đặt**. Nếu Google Play Protect cảnh báo, chọn **Chi tiết → Vẫn cài đặt**.

Yêu cầu: **Android 7.0 (API 24)** trở lên, có kết nối Internet và GPS.
Xem các phiên bản tại [Releases](https://github.com/Anhkiet10/FOODMAPVN-LTTBDD/releases).

</td>
</tr>
</table>

## ✨ Tính năng

### 👤 Khách và Người dùng
| Nhóm | Chức năng |
|---|---|
| **Khám phá** | Chọn vùng (34 tỉnh, thành), xem đặc sản và quán nổi bật, lọc theo khoảng giá, khoảng cách, điểm uy tín, quán đang mở cửa |
| **Bản đồ** | Hiển thị quán trên bản đồ OpenStreetMap, định vị vị trí hiện tại, vẽ đường đi tới quán |
| **Tìm kiếm** | Tìm món, quán không dấu, lưu lịch sử tìm kiếm |
| **Chi tiết quán và món** | Thực đơn, ảnh, khoảng giá, điểm uy tín, nhãn *Đã xác thực*, cảnh báo giá cao bất thường |
| **Check-in** | Xác nhận đang ở quán bằng GPS (trong bán kính 100 m) |
| **Đánh giá** | Chấm sao, viết nhận xét, đính kèm ảnh; đánh giá có check-in được gắn nhãn riêng |
| **Cá nhân** | Hồ sơ, huy hiệu, đánh giá của tôi, quán đã lưu, món muốn ăn, thông báo |
| **Cộng đồng** | Đề xuất quán mới, báo cáo nội dung vi phạm, kháng cáo khi bị xử lý |
| **Đăng nhập** | Email và mật khẩu, Google, Facebook, số điện thoại (OTP) |

### 🏪 Doanh nghiệp
- Đăng ký doanh nghiệp (chủ quán), chờ Admin duyệt.
- Quản lý quán của tôi: thông tin, thực đơn, giá, ảnh món.

### 🛡️ Admin
- Tổng quan số liệu hệ thống.
- Duyệt đề xuất quán và hồ sơ doanh nghiệp.
- Xử lý báo cáo vi phạm và kháng cáo.
- Quản lý vùng, đặc sản, quán, người dùng (khoá, phân quyền).

## 📸 Ảnh màn hình

| Splash | Khám phá | Bản đồ | Chi tiết quán |
|:---:|:---:|:---:|:---:|
| <img src="source/docs/screenshots/splash.jpg" width="180" /> | <img src="source/docs/screenshots/kham-pha.jpg" width="180" /> | <img src="source/docs/screenshots/ban-do.jpg" width="180" /> | <img src="source/docs/screenshots/chi-tiet-quan.jpg" width="180" /> |
| **Chi tiết đặc sản** | **Check-in** | **Viết đánh giá** | **Tìm kiếm** |
| <img src="source/docs/screenshots/chi-tiet-dac-san.jpg" width="180" /> | <img src="source/docs/screenshots/check-in.jpg" width="180" /> | <img src="source/docs/screenshots/viet-danh-gia.jpg" width="180" /> | <img src="source/docs/screenshots/tim-kiem.jpg" width="180" /> |
| **Hồ sơ** | **Đề xuất quán** | **Thông báo** | **Admin** |
| <img src="source/docs/screenshots/ho-so.jpg" width="180" /> | <img src="source/docs/screenshots/de-xuat-quan.jpg" width="180" /> | <img src="source/docs/screenshots/thong-bao.jpg" width="180" /> | <img src="source/docs/screenshots/admin-tong-quan.jpg" width="180" /> |

## 🧰 Công nghệ

| Thành phần | Công nghệ | Mục đích |
|---|---|---|
| Ngôn ngữ, UI | Kotlin, Jetpack Compose, Material 3 | Giao diện khai báo, Skeleton loading |
| Điều hướng | Navigation Compose | Chuyển màn hình, bottom navigation |
| Kiến trúc | MVVM + Repository, StateFlow | Tách UI, logic và dữ liệu |
| Xác thực | Firebase Authentication | Email, Google (Credential Manager), Facebook, số điện thoại |
| Cơ sở dữ liệu | Cloud Firestore + Security Rules | Lưu dữ liệu, phân quyền theo vai trò |
| Ảnh | Cloudinary (unsigned upload), Coil 3 | Tải ảnh lên, hiển thị ảnh từ URL |
| Bản đồ | MapLibre Android + OpenFreeMap | Bản đồ OpenStreetMap miễn phí, không cần API key |
| Vị trí | Google Play Services Location | Lấy GPS cho check-in và tìm quán gần |
| Thống kê | Firebase Analytics | Theo dõi sự kiện sử dụng |
| Kiểm thử | JUnit 4 | Unit test cho các quy tắc nghiệp vụ |

## 🏗️ Kiến trúc

```
UI (Compose Screen) ──► ViewModel (StateFlow) ──► Repository (interface)
                                                     ├── Firebase*Repository  (Firestore, Auth, Cloudinary)
                                                     └── Fake*Repository      (dữ liệu giả, chạy offline)
                                  domain/ ◄── quy tắc nghiệp vụ thuần Kotlin, có unit test
```

- `di/AppContainer` tự chọn nguồn dữ liệu: **có** `app/google-services.json` thì dùng Firebase, **không có** thì dùng dữ liệu giả (Fake). Nhờ vậy ai clone về cũng chạy được ngay.
- Logic nghiệp vụ (check-in, điểm uy tín, huy hiệu, cảnh báo giá…) nằm trong `domain/`, không phụ thuộc Android, nên kiểm thử dễ.

### Cấu trúc thư mục

```
FOODMAPVN-LTTBDD/
├── Tailieu/
│   └── foodmapvn.pdf              # tài liệu đặc tả
└── source/                        # project Android (mở thư mục này bằng Android Studio)
    ├── app/
    │   └── src/
    │       ├── main/java/com/example/foodmapvn/
    │       │   ├── data/          # model, repository, firebase, fake, cloudinary, location
    │       │   ├── di/            # AppContainer: khởi tạo và chọn repository
    │       │   ├── domain/        # quy tắc nghiệp vụ (BusinessRules, CheckInValidator, TrustScore…)
    │       │   └── ui/            # mỗi chức năng một package: explore, map, place, review, admin…
    │       ├── debug/assets/      # seed-data.json: dữ liệu mẫu (chỉ bản debug)
    │       └── test/              # unit test
    ├── firebase/
    │   ├── firestore.rules        # phân quyền + kiểm tra dữ liệu (tương đương lược đồ CSDL)
    │   └── firestore.indexes.json
    ├── tools/                     # script dựng dữ liệu mẫu từ OpenStreetMap (Python, PowerShell)
    ├── docs/                      # ảnh dùng trong README
    └── FIREBASE_SETUP.md          # hướng dẫn nối Firebase, Cloudinary, đăng nhập bên thứ ba
```

## 📐 Quy tắc nghiệp vụ chính

Khai báo tập trung trong [`domain/BusinessRules.kt`](source/app/src/main/java/com/example/foodmapvn/domain/BusinessRules.kt).

| Mã | Quy tắc | Giá trị |
|---|---|---|
| BR-01 | Khoảng cách tối đa để check-in hợp lệ | 100 m |
| BR-02 | Thời gian chờ giữa 2 lần check-in cùng quán | 12 giờ |
| BR-03 | Đánh giá được gắn nhãn *Check-in* nếu đã check-in trong | 7 ngày |
| BR-05 | Quán *Đã xác thực* khi có đủ | 5 check-in từ 3 người |
| BR-07 | Cảnh báo giá khi vượt cận trên mặt bằng giá | 20% |
| BR-08 | Điểm uy tín = 50% sao + 30% check-in (90 ngày) + 20% giá, trừ 5 điểm mỗi vi phạm | 0–100 |
| BR-09 | Huy hiệu *Người địa phương* | 5 check-in tại 3 quán |
| BR-10 | Trọng số đánh giá của người địa phương | ×1,5 |
| BR-11 | Cảnh báo trùng khi đề xuất quán trong bán kính | 15 m |
| BR-13 | Tạm ẩn nội dung khi bị báo cáo bởi | 3 người khác nhau |

## 🗄️ Cơ sở dữ liệu (Cloud Firestore)

Các collection chính: `users`, `usernames`, `regions`, `dishes`, `places`, `reviews`, `helpful`, `checkins`,
`savedPlaces`, `wishlist`, `badges`, `notifications`, `suggestions`, `businesses`, `reports`, `appeals`, `config`.

Quyền đọc và ghi của từng vai trò, kiểu dữ liệu và trường bắt buộc được kiểm tra trong [`firebase/firestore.rules`](source/firebase/firestore.rules).

## 🚀 Cài đặt và chạy

### Yêu cầu
- **Android Studio** bản mới (hỗ trợ AGP 9), JDK 17 (có sẵn trong Android Studio).
- Máy ảo hoặc điện thoại **Android 7.0+** (minSdk 24, targetSdk 37).

### Chạy nhanh với dữ liệu giả
```bash
git clone https://github.com/Anhkiet10/FOODMAPVN-LTTBDD.git
```
Trong Android Studio chọn **File → Open** → mở thư mục **`FOODMAPVN-LTTBDD/source`** → chờ **Gradle Sync** → bấm **Run ▶**.
Chưa có `google-services.json` thì app tự chạy bằng dữ liệu giả, không cần cấu hình gì thêm.

### Nối Firebase và Cloudinary
> Các đường dẫn trong phần này tính từ thư mục `source/`.

Làm theo hướng dẫn chi tiết trong [**FIREBASE_SETUP.md**](source/FIREBASE_SETUP.md). Tóm tắt:

1. Tạo project Firebase, thêm app Android `com.example.foodmapvn`, tải `google-services.json` vào thư mục `app/`.
2. Bật **Authentication** (Email/Password, Google, Facebook, Phone) và **Firestore** (`asia-southeast1`).
3. Dán nội dung `firebase/firestore.rules` vào tab **Rules** → **Publish**.
4. Tạo *unsigned upload preset* trên Cloudinary, điền `cloud_name` và tên preset vào `app/src/main/res/values/cloudinary.xml`.
5. Thêm **SHA-1** của máy (debug) và của keystore release vào Firebase để đăng nhập Google hoạt động.

### Nạp dữ liệu mẫu
1. Chạy bản **debug**, đăng ký một tài khoản.
2. Trên Firestore Console, sửa `role` của tài khoản đó thành `admin`.
3. Trong app: **Hồ sơ → Nạp dữ liệu mẫu (debug)**. Dữ liệu lấy từ `app/src/debug/assets/seed-data.json`.

### Build APK release
**Build → Generate Signed App Bundle / APK → APK**, chọn keystore, build type `release`.
File ra tại `source/app/release/`.

## 🧪 Kiểm thử

```bash
cd source
./gradlew test
```

| Lớp kiểm thử | Nội dung |
|---|---|
| `CheckInValidatorTest` | Bán kính check-in, thời gian chờ, nhãn check-in của đánh giá |
| `TrustScoreCalculatorTest` | Công thức điểm uy tín, trọng số người địa phương, quán đã xác thực |
| `DomainRulesTest` | Check-in, khoảng giá, cảnh báo giá, điểm uy tín, huy hiệu |
| `ExploreFilterTest`, `DishPlaceSorterTest` | Bộ lọc và sắp xếp danh sách |
| `ProvinceLocatorTest` | Xác định tỉnh, thành từ toạ độ |
| `PhoneNumbersTest` | Chuẩn hoá số điện thoại Việt Nam |

## 🔒 Bảo mật
- `google-services.json`, keystore, mật khẩu **không** đưa lên Git (đã khai báo trong `.gitignore`).
- App chỉ dùng *unsigned upload preset* của Cloudinary, **không** chứa API Secret.
- Facebook App Secret chỉ khai báo trên Firebase Console.

## 👥 Thành viên

| Thành viên | GitHub | Nhiệm vụ chính |
|---|---|---|
| **Hoàng Anh Kiệt** (nhóm trưởng) | [@Anhkiet10](https://github.com/Anhkiet10) | Khung ứng dụng (điều hướng, repository, theme, component), giữ file dùng chung, `firestore.rules`, dữ liệu mẫu, ghép code và kiểm thử toàn luồng · Splash, xin quyền vị trí, Chọn vùng, Khám phá · Chức năng chủ quán: Quán của tôi, quản lý món, đề xuất quán, kháng cáo · Điểm uy tín, mặt bằng giá, cảnh báo giá · Slide, báo cáo LaTeX |
| **Nguyễn Trung Nguyên** | [@trnguyen199](https://github.com/trnguyen199) | Tìm kiếm, bộ lọc nâng cao, lịch sử tìm · Bản đồ ghim quán theo màu uy tín · Chi tiết đặc sản, chi tiết món, chi tiết quán (giá tham khảo, cảnh báo giá, chỉ đường) · Sửa hồ sơ, Đã lưu, Món muốn ăn · Danh sách đánh giá · Check-in (100 m / 12 giờ, huy hiệu vùng) · Viết đánh giá kèm tối đa 5 ảnh (Cloudinary) |
| **Nguyễn Minh Nhật** | [@MinhNhatUTH](https://github.com/MinhNhatUTH) | Đề xuất quán 2 bước, Đề xuất của tôi · Báo cáo vi phạm, Thông báo · Khu quản trị: tổng quan, duyệt quán, xử lý báo cáo, đặc sản và vùng, người dùng (khoá / mở khoá), duyệt món, quản lý doanh nghiệp, gửi thông báo, xử lý kháng cáo, quản lý quán và món |

## 📄 Ghi chú
- Dự án phục vụ mục đích học tập, không kinh doanh.
- Dữ liệu bản đồ © [OpenStreetMap](https://www.openstreetmap.org/copyright) contributors, tile từ [OpenFreeMap](https://openfreemap.org).
- Một số ảnh món ăn lấy từ Wikimedia Commons, chỉ mang tính minh hoạ.
