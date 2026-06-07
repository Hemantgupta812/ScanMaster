# ScanMaster — Play Store publish guide

## Pehle ye ready karo

| Item | Location / size |
|------|-----------------|
| App icon (512×512) | `store-assets/app-icon-512.png` |
| Feature graphic (1024×500) | `store-assets/feature-graphic-1024x500.png` |
| Screenshots | Kam se kam 2, phone 1080×1920 ya zyada |
| Privacy policy URL | Public link (GitHub Pages / Notion / apni site) |
| Release AAB | `app/build/outputs/bundle/release/app-release.aab` |

Listing text: `store-assets/listing/store-listing-en.txt` aur `store-listing-hi.txt`

---

## Step 1 — Google Play Console account

1. [play.google.com/console](https://play.google.com/console) pe jao
2. Developer account banao — **$25 one-time** fee
3. Identity verification complete karo (1–2 din lag sakte hain)

---

## Step 2 — Release keystore (sirf ek baar)

Terminal me project root se:

```bash
keytool -genkey -v -keystore scanmaster-release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias scanmaster
```

- Password yaad rakho — **ye file kho gayi to app update nahi kar paoge**
- `scanmaster-release.jks` ko project root ya safe folder me rakho (git me mat daalo)
- `keystore.properties.example` ko copy karke `keystore.properties` banao aur values bharo

---

## Step 3 — Signed AAB build

```bash
./gradlew bundleRelease
```

Output: `app/build/outputs/bundle/release/app-release.aab`

`keystore.properties` na ho to bhi build chalega, lekin Play Store ke liye signed bundle chahiye.

---

## Step 4 — Play Console me app create

1. **Create app** → naam: **ScanMaster**
2. **App access** → sab features bina login ke → "All functionality available without restrictions"
3. **Ads** → No (agar ads nahi hain)
4. **Content rating** → questionnaire bharo (document scanner = usually Everyone)
5. **Target audience** → 13+ ya jo sahi lage
6. **News app** → No
7. **COVID-19** → No
8. **Data safety**:
   - Camera: document scan ke liye (on-device, server pe nahi bhejte)
   - Photos/files: user scans save karta hai locally
   - Data collect nahi karte / third party ko share nahi → form me honestly bharo
9. **Privacy policy** → public URL paste karo (required)

Sample privacy policy points:
- App offline/local storage use karti hai
- Personal data sell ya share nahi hota
- Camera sirf scan ke waqt

---

## Step 5 — Store listing

**Main store listing** me daalo:

- App name, short & full description (`listing/` files se)
- App icon 512×512 upload
- Feature graphic 1024×500 upload
- **Phone screenshots** — minimum 2:
  1. Home / recent PDFs
  2. Camera ya crop screen
  3. Editor / PDF preview (optional extra)

Screenshot kaise lo: emulator ya apna phone → Power + Volume down, ya Android Studio **Logcat → Device File Explorer** nahi — sidha gallery se export.

**Category:** Productivity  
**Email:** support wala email  
**Default language:** English (India) + Hindi add kar sakte ho

---

## Step 6 — Release upload

1. **Production** (ya pehle **Internal testing** se test karo)
2. **Create new release**
3. `app-release.aab` upload karo
4. Release notes likho, e.g. "Initial release — document scan, crop, PDF save & share"
5. **Review and roll out**

Pehli baar **Internal testing** track recommend — 100 testers tak, review fast.

---

## Step 7 — 16 KB page size (Android 15+)

Google ko native libraries 16 KB aligned chahiye.

- Project me `android.bundle.enableNativeLibraryCompression=false` set hai
- Upload ke baad Play Console **pre-launch report** check karo
- Agar warning aaye: OpenCV / SQLCipher versions update karni pad sakti hain

---

## Checklist

- [ ] Keystore backup safe jagah pe
- [ ] `versionCode` har update pe +1 (`app/build.gradle.kts`)
- [ ] Privacy policy URL live
- [ ] 2+ screenshots
- [ ] Data safety form complete
- [ ] Internal test install → scan → crop → PDF → share test
- [ ] Production release submit

---

## Common rejections avoid karo

- Privacy policy missing ya broken link
- Data safety form camera/storage se match na kare
- Misleading screenshots (jo app me nahi hai wo mat dikhao)
- Copyright name — "CamScanner" jaisa naam mat use karo listing me

---

## Support

Play Console → **Policy status** aur **Android vitals** regularly dekho.  
Update ke liye: `versionCode` badhao → `bundleRelease` → naya AAB upload.
