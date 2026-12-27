# आपली फुलंब्री | Aapli Phulambri — DEMO

Bilingual (Marathi / English) Android demo for Phulambri Nagar Panchayat. SAMPLE DATA only.
No network permission, no live government systems, no payments, no real citizen data.

## Build status
- Domain logic (models, repository, role routing): compiled with Kotlin 2.0.21, 8/8 JUnit tests pass.
- Android UI: **NOT compiled**. The authoring machine had no Android SDK and could not download one.
- APK: **not generated or verified**.

## Get the APK without Android Studio (GitHub Actions)
1. Create a private GitHub repository.
2. Upload the *contents* of this folder, including the hidden `.github` folder.
3. Open the **Actions** tab, run **Build demo APK**.
4. Download the artifact `aapli-phulambri-debug-apk`, unzip, copy `app-debug.apk` to the phone.
If the run fails, the log names the file and line to fix.

## Build with Android Studio
Requirements: recent Android Studio, JDK 17, Android SDK 35.
Open this folder and let Gradle sync, then Build > Build APK(s). Or with Gradle 8.9+ installed:

    gradle :app:testDebugUnitTest :app:assembleDebug

(No Gradle wrapper is included. `gradle wrapper --gradle-version 8.9` creates one.)
APK path: `app/build/outputs/apk/debug/app-debug.apk`. Install: `adb install -r <path>`, or open the file on the phone
and allow installs from that source.

## Demo roles (simulated sign-in)
| Role | Workspace | Can change |
|---|---|---|
| Resident | Resident | own complaints |
| Department Officer | Admin | grievances, projects |
| Field Supervisor | Admin | field checklists, internal notes |
| Chief Officer | Both (can switch) | all, including notices |

## Structure
    app/src/main/java/in/demo/phulambri/
      data/   Models, Seed, Repository (saves to a private file), Access (role rules)
      ui/     Components, AppNav, Auth, Resident, Admin, More
      MainViewModel, MainActivity
    app/src/test/   unit tests
    docs/           demo script; screenshots

`docs/screenshots` are from the **HTML design preview**, not from the Android app.

## Differences from the brief
- Marathi and English only (no Hindi), as requested.
- Marathi headings that arrived as unreadable boxes in the brief were rewritten; please proofread all Marathi.
- Offline is a toggle (the app never uses the network). Site photos are drawn illustrations.
- The HTML preview is a simpler mock: no photo picker, fewer filters, and nothing survives a reload.

## Limitations and production requirements
Real authentication (e.g. OTP) with server-side role assignment by an authorised admin; server with access control,
audit and backups; encryption and a privacy notice (DPDP Act); official integrations; accessibility testing on devices;
Marathi review; written permission for the photo and name; policy, procurement and hosting approval.
Before official or election-period use, have the Panchayat decide whether an office-bearer's photo may appear
(Model Code of Conduct), and note the party badge visible on the shirt.
