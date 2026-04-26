# MediRDV

A native Android application for managing medical appointments in a clinic, with role-based access for **doctors** (médecin) and **secretaries** (secrétaire). Built in Java with a Supabase REST backend.

---

## Features

- **Role-based authentication** — separate login/register flows for doctors and secretaries
- **Strong password validation** — live strength meter (4-segment colored bar) and a checklist of 5 requirements (length ≥ 8, uppercase, lowercase, digit, symbol) that turn green as the user types
- **Show/hide password** toggle on every password field
- **Appointment management (CRUD)** — create, view, edit, and delete patient appointments (patient name, date, time, motif)
- **Filter & list views** — list all appointments, filter by date, see today's count and total count
- **Persistent session** — the user stays logged in via `SharedPreferences` until they sign out
- **Clean medical UI** — green/orange medical theme with rounded cards, custom icons, and accessible color contrast

## Screens

| Screen | Purpose |
|---|---|
| `MainActivity` | Landing screen with Login / Register entry points |
| `LoginActivity` | Sign in (with role selector + strength bar) |
| `RegisterActivity` | Create account (with strength meter + requirements checklist) |
| `HomeActivity` | Appointment list, filters, counters, sign-out |
| `RdvFormActivity` | Create / edit an appointment |

## Tech Stack

- **Language**: Java 11
- **Min SDK**: 24 (Android 7.0)  ·  **Target/Compile SDK**: 36
- **Build**: Gradle (Kotlin DSL)
- **UI**: AppCompat + Material Components, custom vector drawables
- **Backend**: [Supabase](https://supabase.com) REST API (PostgREST)
- **Networking**: `HttpURLConnection` + a thread pool (no third-party HTTP client)
- **Password storage**: SHA-256 hash before sending to backend

## Project Structure

```
app/src/main/
├── java/com/example/medirdv/
│   ├── MainActivity.java
│   ├── LoginActivity.java
│   ├── RegisterActivity.java
│   ├── HomeActivity.java
│   ├── RdvFormActivity.java
│   ├── SupabaseClient.java     # All REST calls (auth + RDV CRUD)
│   ├── SessionManager.java     # SharedPreferences-based session
│   ├── PasswordStrength.java   # Password rules + scoring
│   ├── User.java
│   └── Rdv.java
└── res/
    ├── layout/                 # XML screens
    ├── drawable/               # Icons, gradients, strength segments
    └── values/                 # colors, strings, themes
```

## Backend Setup (Supabase)

The app expects two tables in your Supabase project. Create them via the SQL editor:

```sql
-- Users
create table users (
    id        bigserial primary key,
    nom       text     not null,
    email     text     not null unique,
    password  text     not null,        -- SHA-256 hex from the client
    role      text     not null check (role in ('MEDECIN','SECRETAIRE'))
);

-- Appointments (rendez-vous)
create table rdvs (
    id       bigserial primary key,
    patient  text not null,
    date     text not null,             -- ISO yyyy-MM-dd
    time     text not null,             -- HH:mm
    motif    text not null
);
```

Then point the app at your project by editing the two constants in [`SupabaseClient.java`](app/src/main/java/com/example/medirdv/SupabaseClient.java):

```java
private static final String SUPABASE_URL = "https://<your-project>.supabase.co";
private static final String SUPABASE_KEY = "<your-anon-or-publishable-key>";
```

> Heads-up: hashing on the client and querying with `password=eq.<hash>` is fine for a school project but is **not** how production auth should be done. For a real deployment use Supabase Auth (`auth.users`) instead of a custom `users` table.

## Build & Run

### Android Studio (recommended)
1. **File → Open** and pick the project root.
2. Let Gradle sync.
3. Pick a device (physical with USB debugging, or an emulator from **Tools → Device Manager**).
4. Hit **Run** (Shift+F10).

### Command line
```bash
# Debug APK at app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleDebug

# Install onto a connected device/emulator
./gradlew installDebug
```

On Windows use `gradlew.bat` instead of `./gradlew`.

## Password Policy

Enforced client-side by [`PasswordStrength.java`](app/src/main/java/com/example/medirdv/PasswordStrength.java) on both the signup and login screens:

- At least **8 characters**
- At least **one uppercase letter** (A–Z)
- At least **one lowercase letter** (a–z)
- At least **one digit** (0–9)
- At least **one symbol** (`!@#$%…`)

The strength meter colours: red (faible) → orange (moyen) → yellow (bon) → green (fort).

## Permissions

The app only requires `android.permission.INTERNET` (declared in [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml)) — no location, contacts, or storage access.

## License

Personal / educational project. Add a `LICENSE` file if you intend to share it.
