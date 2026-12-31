# Redeck Staff (Android)

The Android staff app. It shows the staff page from the Redeck office server, so it always
matches the current version of Redeck, and it shows a notification whenever a new client
enquiry, job or site issue is raised.

## What the staff app does
- **Daily attendance by site:** shows today's sites for the team. For each site, mark every
  team member Present, Absent, On leave, Weekly off or Public holiday, with overtime hours.
  Attendance is saved to the same attendance records as the desktop app.
- **Report an issue:** choose the site, type and priority, describe the problem and add photos.
  Each issue becomes an open work order on the desktop (Work Orders & Complaints).
- **Alerts:** new enquiries, new jobs (variation works), new work orders and new issues.

## Build it (one time, on a Windows PC with Android Studio)
1. Install **Android Studio** (Hedgehog 2023.1.1 or newer, free from developer.android.com).
2. Open Android Studio, choose **Open**, and select the `RedeckStaff` folder.
3. Wait for "Gradle sync" to finish. Android Studio creates the Gradle wrapper automatically.
4. **Build > Build Bundle(s) / APK(s) > Build APK(s)**. The APK is in `app/build/outputs/apk/debug/`.
5. Copy `app-debug.apk` to the phone and install it (allow "Install unknown apps" for the file manager).

To run it straight from the PC instead, connect the phone with USB debugging on and press **Run**.

## First use on a phone
1. Connect the phone to the **office Wi-Fi** (or to the office VPN when working outside).
2. Open **Redeck Staff**. Enter the office server address, for example `192.168.0.47:47615`.
   The server PC must be running **Redeck Server (network)**.
3. Sign in with the staff account. The administrator sets the role to **Staff** and the team.
4. Allow notifications when asked. A "Listening for new enquiries, jobs and issues" notice stays
   in the status bar; this is what keeps notifications working when the app is closed.

## How it stays in sync
- The screens come from the server, so an update to Redeck appears in the app without
  reinstalling it.
- Notifications use a long-poll connection to the server: the server answers as soon as
  something new is raised, so alerts arrive within about a second on the office network.
- The phone must be able to reach the server. Outside the office, use the office VPN.

## Notes and limits
- Sign-in uses the same cookie as the web page. If the phone shows "sign in" repeatedly, check
  that the server address is correct and that the session has not expired (12 hours idle).
- The app uses plain http on the office network (cleartext is allowed). Do not expose the
  server to the internet without HTTPS.
- Battery: the status notification keeps a light connection open; it uses very little power.
- Phone restarts: the app starts listening again after the phone restarts.
