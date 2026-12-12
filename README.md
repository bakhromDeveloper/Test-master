<p align="center"><img src="screenshots/icon.png" width="96" alt="Test Master icon"></p>

# Test Master

An offline English grammar trainer for Android. 400 multiple-choice questions are arranged in 40 sections that go from simple to hard, and each section opens only after the one before it is passed.

## Screenshots

| Home | Contents | Question |
| --- | --- | --- |
| ![Home](screenshots/home.png) | ![Contents](screenshots/contents.png) | ![Question](screenshots/question.png) |

| Result | Answer review | Dark theme |
| --- | --- | --- |
| ![Result](screenshots/result.png) | ![Answer review](screenshots/review.png) | ![Dark theme](screenshots/dark.png) |

## Features

- **Step-by-step contents.** Four levels (Elementary, Pre-Intermediate, Intermediate, Upper-Intermediate), ten sections in each, ten questions in a section. Only the first section is open at the start; scoring 7 out of 10 opens the next one, and locked sections cannot be started.
- **Tests.** One question at a time with four options that are shuffled on every attempt. After an answer the app marks the right option and shows a one-line explanation. A question can be skipped; skips are counted separately.
- **Question bar.** A row of bars at the top of the test shows which questions of the attempt were right, wrong or skipped.
- **Result and review.** Percent, one to three stars (70 / 80 / 90 %), counts of correct, wrong and skipped answers, and a "Review answers" list with your answer next to the right one.
- **Progress.** The home screen shows sections passed, correct, wrong and skipped answers, accuracy, progress in each level, a day streak and the number of questions answered today.
- **Saved questions.** The bookmark on the test screen saves a single question; saved questions are listed with their answers and explanations.
- **Mistakes.** Questions answered wrongly are collected in their own list and can be practised again; a question leaves the list once it is answered correctly.
- **Dark theme** and a "Reset progress" action.

## Question bank

The questions are original and live in a plain text file, `app/src/main/assets/tests.txt`:

```
# Level
## Section title
question|correct answer|wrong|wrong|wrong|explanation
```

The correct answer is written first and the app shuffles the options. Adding a section means adding lines to this file; no code changes are needed.

## Tech

- Kotlin, XML layouts, Material 3
- MVP for the test screen (`TestContract`, `TestPresenter`, `TestActivity`)
- `SharedPreferences` for progress; no network, no accounts
- minSdk and other build settings: see `app/build.gradle.kts`

Package: `uz.bakhrom.testmaster`

```
app/src/main/java/uz/bakhrom/testmaster
├── app/            Application class
├── data/           models, question bank parser, progress store
├── repository/     unlock rules, statistics, saved questions, mistakes
└── mvp/screens/    main, contents, test, result, saved
```

## Build

```
git clone https://github.com/bakhromDeveloper/Test-master.git
cd Test-master
./gradlew assembleDebug
```

## Limitations

- English grammar only; the interface is in English.
- Progress is stored on the device and is lost when the app's data is cleared.
