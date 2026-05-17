# GymSync — Wear OS Fitness Tracker

A native fitness tracking app for Wear OS smartwatches, built with Jetpack Compose. Design your workout plans from a web companion app, sync them to your wrist via Firebase, and train — no phone needed.

<br/>

<p align="center">
  <img src="img/intro_screen.png" width="160"/>
  &nbsp;&nbsp;
  <img src="img/exercise_screen.png" width="160"/>
  &nbsp;&nbsp;
  <img src="img/timer_screen.png" width="160"/>
  &nbsp;&nbsp;
  <img src="img/done_screen.png" width="160"/>
</p>

---

## Features

- **Workout plan sync** — create plans on the web, sync to your watch via Firestore
- **Strength & cardio tracking** — weight/reps for strength, timer/distance for cardio
- **Automated rest timer** — circular countdown that starts automatically after each set
- **Personal records** — detects new PRs instantly, estimates 1-Rep Max (Epley formula)
- **Workout history** — every session logged with duration, heart rate, and calories
- **Dark & Light themes** — full theme support, switch from Settings
- **Offline mode** — works without an account using local Room database
- **Google Sign-In** — optional cloud sync across devices

---

## App Walkthrough

### Sign In

<table>
  <tr>
    <td width="200" align="center">
      <img src="img/intro_screen.png" width="180"/>
    </td>
    <td valign="top" style="padding-left: 24px;">
      <h4>Authentication Screen</h4>
      <p>
        The entry point of GymSync. Sign in with your Google account to enable cloud sync — your plans are fetched from Firebase Firestore and kept in sync automatically.
      </p>
      <p>
        Prefer to train without an account? Tap <strong>Usa offline</strong> to use the app entirely locally. All workout data is stored on-device with Room and no network connection is required.
      </p>
    </td>
  </tr>
</table>

---

### Workout Plans

<table>
  <tr>
    <td width="200" align="center">
      <img src="img/your_plan_screen.png" width="180"/>
    </td>
    <td valign="top" style="padding-left: 24px;">
      <h4>Plan List — Dark Mode</h4>
      <p>
        After signing in, GymSync displays your full list of workout plans synced from the companion web app. Each card shows the plan name and the total number of exercises it contains. Scroll with the watch crown or swipe to navigate between plans.
      </p>
    </td>
  </tr>
  <tr><td colspan="2"><br/></td></tr>
  <tr>
    <td width="200" align="center">
      <img src="img/your_plans_light_screen.png" width="180"/>
    </td>
    <td valign="top" style="padding-left: 24px;">
      <h4>Plan List — Light Mode</h4>
      <p>
        The same screen in Light Mode, showcasing GymSync's full theme support. Plans with an active streak display a 🔥 badge — a visual motivator that tracks how many consecutive sessions you have completed for that plan. Theme can be changed at any time from the Settings screen.
      </p>
    </td>
  </tr>
</table>

---

### Training

<table>
  <tr>
    <td width="200" align="center">
      <img src="img/train_screen.png" width="180"/>
    </td>
    <td valign="top" style="padding-left: 24px;">
      <h4>Exercise List</h4>
      <p>
        Once you start a plan, GymSync shows the full exercise queue. Exercises are grouped by type — <strong>CARDIO</strong> sections display duration and target speed (e.g. Tapis roulant at 8.5 km/h for 10 min), while strength exercises show target sets and reps. The active timer at the top tracks total workout elapsed time.
      </p>
    </td>
  </tr>
  <tr><td colspan="2"><br/></td></tr>
  <tr>
    <td width="200" align="center">
      <img src="img/exercise_screen.png" width="180"/>
    </td>
    <td valign="top" style="padding-left: 24px;">
      <h4>Strength Exercise — Dark Mode</h4>
      <p>
        The core training screen for strength exercises. The large center display shows current <strong>KG</strong> and <strong>REPS</strong> targets side by side. Set-dot indicators at the top track progress through each set of the exercise. Tap <strong>Done</strong> when the set is complete — the rest timer starts automatically. Tap the gear icon to adjust weight and reps on the fly.
      </p>
    </td>
  </tr>
  <tr><td colspan="2"><br/></td></tr>
  <tr>
    <td width="200" align="center">
      <img src="img/exercise_light_screen.png" width="180"/>
    </td>
    <td valign="top" style="padding-left: 24px;">
      <h4>Strength Exercise — Light Mode</h4>
      <p>
        The same exercise screen rendered in Light Mode with a full azure blue color palette. For bodyweight exercises, only the <strong>REPS</strong> value is displayed. The interface adapts automatically to the exercise type — no weight field is shown when it is not applicable.
      </p>
    </td>
  </tr>
</table>

---

### Rest Timer

<table>
  <tr>
    <td width="200" align="center">
      <img src="img/timer_screen.png" width="180"/>
    </td>
    <td valign="top" style="padding-left: 24px;">
      <h4>Rest Timer — Dark Mode</h4>
      <p>
        After completing a set, GymSync automatically launches the rest timer. A green circular arc sweeps around the watch face as the countdown progresses — giving you an instant visual sense of how much rest remains without reading a number. The elapsed workout time is shown at the top. Tap <strong>Skip</strong> to jump straight to the next set when you are ready.
      </p>
      <p>
        An optional <strong>Rest end sound</strong> can be enabled in Settings to alert you when the countdown hits zero.
      </p>
    </td>
  </tr>
  <tr><td colspan="2"><br/></td></tr>
  <tr>
    <td width="200" align="center">
      <img src="img/timer_light_screen.png" width="180"/>
    </td>
    <td valign="top" style="padding-left: 24px;">
      <h4>Rest Timer — Light Mode</h4>
      <p>
        The rest timer in Light Mode. The circular arc and countdown adapt to the active theme while maintaining the same glanceable layout optimized for a round watch face.
      </p>
    </td>
  </tr>
</table>

---

### Workout Complete

<table>
  <tr>
    <td width="200" align="center">
      <img src="img/done_screen.png" width="180"/>
    </td>
    <td valign="top" style="padding-left: 24px;">
      <h4>Session Summary</h4>
      <p>
        When the last set of the last exercise is completed, GymSync shows a full session summary. At a glance you can see:
      </p>
      <ul>
        <li><strong>Exercises completed</strong> out of the total plan</li>
        <li><strong>Total sets</strong> performed</li>
        <li><strong>Average heart rate</strong> (bpm) via the Health Services API</li>
        <li><strong>Calories burned</strong> (kcal)</li>
        <li><strong>New personal records</strong> set during the session, highlighted with a ★</li>
      </ul>
      <p>The session is automatically saved to history and synced to Firestore.</p>
    </td>
  </tr>
</table>

---

### History & Records

<table>
  <tr>
    <td width="200" align="center">
      <img src="img/history_screen.png" width="180"/>
    </td>
    <td valign="top" style="padding-left: 24px;">
      <h4>Workout History</h4>
      <p>
        Every completed session is logged in the History screen. Each entry shows the plan name, date and time, total workout duration, sets completed, and average heart rate. Sessions are listed in reverse chronological order so your most recent workout is always at the top.
      </p>
    </td>
  </tr>
  <tr><td colspan="2"><br/></td></tr>
  <tr>
    <td width="200" align="center">
      <img src="img/personal_records_screen.png" width="180"/>
    </td>
    <td valign="top" style="padding-left: 24px;">
      <h4>Personal Records</h4>
      <p>
        GymSync automatically tracks your best performance for each exercise. Each record shows the exercise name, the date it was set, the weight lifted, and an estimated <strong>1-Rep Max</strong> calculated via the Epley formula (<code>weight × (1 + reps / 30)</code>). When you beat a record mid-session, the app flags it immediately on the Done screen.
      </p>
    </td>
  </tr>
</table>

---

### Settings

<table>
  <tr>
    <td width="200" align="center">
      <img src="img/settings_screen.png" width="180"/>
    </td>
    <td valign="top" style="padding-left: 24px;">
      <h4>Settings</h4>
      <p>Accessible from any exercise screen via the gear icon. Configurable options:</p>
      <ul>
        <li><strong>Metronome</strong> — plays an audible click at a fixed BPM during exercise sets to help maintain a consistent rep cadence</li>
        <li><strong>Rest end sound</strong> — plays a tone when the rest timer reaches zero</li>
        <li><strong>Theme</strong> — switch between Dark, Light, and Auto (follows system preference)</li>
        <li><strong>Screen timeout</strong> — configurable in 5-second increments to keep the display on longer during training</li>
      </ul>
    </td>
  </tr>
</table>

---

## Architecture

```
wearos-technogym/
├── wear/          # Wear OS app (Kotlin, Jetpack Compose)
│   └── app/src/main/java/com/technogym/wear/
│       ├── data/          # Room database, Firestore repository
│       ├── di/            # Hilt dependency injection
│       ├── domain/        # AppSettings, RestTimer, business logic
│       ├── presentation/  # Compose screens and ViewModels
│       └── service/       # ExerciseService (foreground service)
├── web/           # Companion web app (React, TypeScript, Vite)
│   └── src/
│       ├── components/    # ExerciseForm, ExerciseList
│       ├── hooks/         # useAuth
│       ├── pages/         # Login, Dashboard, PlanEditor
│       └── services/      # planService (Firestore CRUD)
└── firebase/      # Firestore security rules and indexes
```

**Wear OS:** Kotlin · Jetpack Compose for Wear OS · Hilt · Room · Firebase Auth & Firestore · Health Services API  
**Web:** React 18 · TypeScript · Vite · Firebase Auth & Firestore

---

## Setup

### 1. Create a Firebase Project

1. Go to [Firebase Console](https://console.firebase.google.com/) and create a new project
2. Enable **Authentication** → Sign-in method → **Google**
3. Enable **Firestore Database** → Start in production mode

### 2. Deploy Firestore Security Rules

```bash
npm install -g firebase-tools
firebase login
cd firebase
firebase use --add        # select your project
firebase deploy --only firestore:rules
```

### 3. Web Companion App

The web app is where you create and manage workout plans that sync to your watch.

#### Register a Web App in Firebase

Firebase Console → Project settings → Your apps → **Add app → Web**. Copy the config values.

#### Configure environment

```bash
cd web
cp ../.env.sample .env.local
```

Fill `web/.env.local` with your project values:

```env
VITE_FIREBASE_API_KEY=...
VITE_FIREBASE_AUTH_DOMAIN=your-project.firebaseapp.com
VITE_FIREBASE_PROJECT_ID=your-project-id
VITE_FIREBASE_STORAGE_BUCKET=your-project.firebasestorage.app
VITE_FIREBASE_MESSAGING_SENDER_ID=...
VITE_FIREBASE_APP_ID=...
```

#### Run locally

```bash
cd web
npm install
npm run dev
```

Open [http://localhost:5173](http://localhost:5173), sign in with Google, and create your first workout plan.

---

### 4. Wear OS App

#### Register an Android App in Firebase

Firebase Console → Project settings → Your apps → **Add app → Android**

- Package name: `com.technogym.wear`
- Download `google-services.json` → place it at `wear/app/google-services.json`

#### Add your SHA-1 fingerprint

Google Sign-In on Android requires your debug keystore SHA-1 to be registered in Firebase.

```bash
keytool -list -v \
  -keystore ~/.android/debug.keystore \
  -alias androiddebugkey \
  -storepass android -keypass android
```

Copy the **SHA-1** value and add it in Firebase Console → Project settings → Your Android app → **Add fingerprint**.

#### Configure local.properties

```bash
cp wear/local.properties.example wear/local.properties
```

Edit `wear/local.properties`:

```properties
sdk.dir=/path/to/your/Android/sdk
GOOGLE_WEB_CLIENT_ID=your_web_client_id.apps.googleusercontent.com
```

> **Where to find the Web Client ID:** Firebase Console → Authentication → Sign-in method → Google → Web SDK configuration → **Web client ID**. It ends in `.apps.googleusercontent.com`.

#### Build and install

Open the `wear/` folder in Android Studio, connect your Wear OS device (or start a Wear OS emulator), and click **Run ▶**.

---

## Offline Mode

Sign-in is entirely optional. Tap **"Usa offline"** on the login screen to skip authentication. All data is stored locally using Room. Plans created locally are not synced to Firebase.

---

## Contributing

1. Fork the repo
2. Create a feature branch: `git checkout -b feat/your-feature`
3. Commit using conventional commits: `git commit -m 'feat: add your feature'`
4. Push and open a Pull Request

---

## License

MIT
