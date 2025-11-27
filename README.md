Thusa – Emergency SOS & Reporting App
Thusa is a Kotlin-based Android application designed to help people in South Africa quickly access emergency support, report incidents, and stay informed through real-time announcements.
It focuses on improving response around gender-based violence, crime, and community safety by combining location-aware SOS, incident reporting, and a community information layer.

Features:
One-Tap SOS
Large SOS button to send an emergency alert with the user’s current location.
SOS events are stored in Firebase (and cached locally for offline use).

Incident Reporting:
Users can submit structured incident reports (category, description, location).
Reports are stored in Firebase for use by emergency services or operators.

Announcements Feed:
Timeline of public safety and community announcements (e.g. crime alerts, outages, community events).
Category filters: All, Business, Entertainment, General, Health, Science, Sports, Community Outreach, Infrastructure, Education, Technology, Other.

Offline-First with Sync:
Room database used for offline storage of SOS events and reports.
Pending actions are synchronized to Firebase when connectivity is restored, following offline-first patterns.​

Authentication & User Profile:
Firebase Authentication with email/password and Google Sign-In.
User profile stores name, display name, phone, emergency contact, and language preference.

Multi-Language Support:
Full UI available in:
English
isiZulu
isiXhosa
Sesotho
Afrikaans
User-selectable language in registration and settings; choice is persisted and the app is updated at runtime.

Push Notifications
Firebase Cloud Messaging used to notify users when:
A report has been successfully submitted.

Other future events (e.g. responses, status updates) occur.​

User Dashboard

Central landing screen after login.
Quick access to:
SOS button
Report incident view
Announcements view
Settings and profile

Architecture & Tech Stack:
Client
Kotlin, Android (View system + ViewBinding)
Architecture-friendly separation: Activities + data classes + Room DB + Retrofit for REST calls
FusedLocationProvider for GPS/location-based SOS and reports

Backend & Cloud
Firebase Authentication – user login, SSO where configured.​
Firebase Firestore – primary cloud data storage for users, SOS events, reports, announcements.
Firebase Cloud Messaging – push notifications on report submission and future triggers.​

Node.js/Express REST API with Firebase Admin SDK to:
Accept /sos and /reports POST requests.
Persist to Firestore.
Trigger FCM notifications.

Offline & Sync
Room database tables for:
Pending SOS events
Pending incident reports

Sync job that:
Reads unsynced entries from Room.
Sends them to Firestore / REST API when network is available.
Marks them as synced locally.

Project Structure (High Level)
app/src/main/java/...

ui/
SplashActivity
LoginActivity
RegisterActivity
DashboardActivity
ReportActivity
AnnouncementsActivity
SettingsActivity

data/
AppDatabase (Room)
OfflineDao
RetrofitClient + SOSApi / ReportApi

model/
User
IncidentReport
Announcement
LocalSOS
LocalReport

util/
LocaleUtils (dynamic language switching)

app/src/main/res/
layout/ – XML layouts for each screen
values/strings.xml – English strings
values-zu/strings.xml – isiZulu
values-xh/strings.xml – isiXhosa
values-st/strings.xml – Sesotho

Getting Started
Clone the repository
git clone https://github.com/<your-username>/thusa.git
cd thusa
Firebase Setup

Create a project in the [Firebase Console].​
Add an Android app using your package name.
Download google-services.json and place it in app/.

Enable:
Authentication (Email/Password, Google if needed)
Firestore
Cloud Messaging
Android Studio
Open the project in Android Studio (latest stable).
Ensure Kotlin and Android Gradle Plugin are up to date.
Sync Gradle and run the app on a device/emulator (API level 24+ recommended).

Optional: Backend REST API
Set up the Node.js/Express + Firebase Admin SDK backend if you want a server-driven workflow for /sos and /reports.
Update RetrofitClient base URLs in the Android app to point to your API endpoint.

Usage
Registration & Login
New users register with name, display name, phone, emergency contact, email, password, and preferred language.
Returning users can log in and will see the dashboard in their chosen language.

Dashboard
Tap SOS for immediate emergency alert (online or offline).
Tap Report Incident to create a detailed incident report.
Tap Announcements to view and filter community and safety announcements.

Settings
Edit profile information and emergency contact.
Change language and instantly refresh the UI across the app.

Roadmap / Future Work
Role-based views for responders vs. citizens.
Map-based views for incidents and SOS locations.
Admin/municipal dashboards for aggregated reporting.
Stronger integration with local emergency services.

Contributing
Contributions are welcome. You can help with:
UI/UX improvements
Additional localization and translation refinements
Backend scalability and security hardening
Testing, documentation, and accessibility
Fork the repo.
Create your feature branch: git checkout -b feature/my-feature.
Commit changes: git commit -m "Add my feature".
Push to branch: git push origin feature/my-feature.
Open a Pull Request.


values-af/strings.xml – Afrikaans

drawable/ – app logo and icons
