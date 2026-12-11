# Project Rules (`DogApp`)

## Project context (Entrega 2)

This repository (https://github.com/Ckancord33/equipoSiete-2) is **Entrega 2 (Miniproyecto 2, Sprint 1, Version 2.0)** of DogApp. The original project (Entrega 1) lives at https://github.com/Ckancord33/equipoSiete. At the professor's request, this repo and its Jira board (project `KAN`: https://dog-app-2.atlassian.net/jira/software/projects/KAN/list) were created from scratch.

- The grading rubric and user stories are in `docs/HU_miniproyectoDogApp_Pro2.pdf`. They **replace** `docs/HU_miniproyectoDogApp_Pro1.pdf`. When they disagree, Pro2 wins.
- The app is being adapted to meet the new rubric. Treat Room, biometric login and any other Entrega 1 code that Pro2 makes obsolete as **legacy to remove**, not as a pattern to copy.

### Rubric targets (what the work is graded on)

- **RA-1 (60%):** MVVM with Repository, **Dagger Hilt**, behavior as described in the user stories, **Cloud Firestore**, **Firebase Authentication**, and unit tests with **JUnit + Mockito** (at least 50% of the methods of each ViewModel must be tested).
- **RA-2 (20%):** UI as shown in the user stories.
- **RA-3 (20%):** Jira tasks moved through `Por hacer` / `En curso` / `Hecho`, and GitHub history showing real team work during the sprint.
- **General criterion:** any code left without function after the changes **must be deleted**. Never leave dead or unused code, resources, dependencies, or files.
- Sprint window: 2026-12-01 18:00 to 2026-12-15 18:00. No commits after the deadline.

### User stories at a glance (Pro2)

- `HU 0.1` Splash (new): dark blue, animated icon, white `DogApp` text, 5 seconds, then `HU 1.0`.
- `HU 1.0` Login and Register: Firebase Auth with email (max 40) and numeric password (max 6). Toasts: `Login incorrecto`, `Error en el registro`.
- `HU 2.0` Home: appointment list read from Firestore.
- `HU 3.0` New appointment: saved to Firestore; Toast `Selecciona un síntoma` when no symptom is chosen.
- `HU 4.0` Detail: data from Firestore; delete removes the document immediately (no confirmation dialog required).
- `HU 5.0` Edit appointment: updates the Firestore document and the breed image.

## Rules

1. **Keep `README.md` synchronized:** Whenever a change affects anything documented in `README.md` (dependencies, SDK/Gradle versions, architecture, API endpoints, repository structure, user stories status, or project links), update `README.md` accurately in the same task.
2. **Always use Data Binding:** Always connect XML layouts to Kotlin code using Android Data Binding (`<layout>` root tag in XML and the generated binding classes in Activities/Fragments/Adapters). Do not use `findViewById` or plain View Binding instead of Data Binding.
3. **Follow the official color palette:** Always use the color tokens documented in `COLOR_PALETTE.md` and defined in `app/src/main/res/values/colors.xml` (`@color/...`). Never hardcode hex color values in XML layouts, drawables, or Kotlin code.
4. **Follow the course style:** Before writing code, read `COURSE_STYLE_GUIDE.md`. Use the topics seen in class and follow the professor's coding patterns described there, plus the Entrega 2 additions it lists (Firebase, Hilt, Mockito).
5. **Use the Entrega 2 stack:** persistence in Cloud Firestore, authentication with Firebase Authentication, dependency injection with Dagger Hilt, breed data from Retrofit (Dog CEO). Do not add new Room code.
6. **No dead code:** when a change makes code, resources, layouts, strings, or dependencies unused, delete them in the same task.
7. **Do not copy the professor's deliberate bad practices:** the class repos for Hilt and Firebase (`docs/class_repositories.md`, class 12) intentionally include anti-patterns (for example `FirebaseAuth.getInstance()` inside a ViewModel, `FirebaseFirestore.getInstance()` inside a Fragment, a Repository instantiated by hand). Follow their structure but never those practices: see `COURSE_STYLE_GUIDE.md` section 7.5. Firebase and Retrofit instances are provided by a Hilt module and injected into Repositories; Fragments never access the database.
8. **Test the ViewModels:** every ViewModel needs JUnit + Mockito unit tests covering at least 50% of its methods.
