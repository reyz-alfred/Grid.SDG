# EcoLearn SDG App

A Java object-oriented desktop application on **SDG 4: Quality Education**, built as a group
project for TMF2954 Java Programming (UNIMAS, Semester 2, 2025/26). The Swing GUI is sized for
a smartphone-style screen but runs on a desktop.

## Features
- **Learning module:** slide-based educational content with navigation and media support
- **Quiz module:** 20 questions (multiple choice, true/false, fill in the blank), shuffled each
  round, with a 15-second timer per question
- **Gamification:** points with streak bonuses, stars, badges, motivational messages,
  sound effects and background music
- **Leaderboard:** top 10 scores saved to a text file, so scores persist between runs

## OOP concepts used
- **Interfaces:** `SystemManager`, `Navigable`, `RewardSystem`, `Evaluation`
- **Inheritance and overriding:** `GamificationEngine` extends `QuizModule`
- **Overloading:** `getQuestionData()`
- **Custom exception:** `QuizException`, used for score saving and loading errors

## Team
- Reynoldson (system and main class, tester)

- Caleb (learning module) 

- Fahdil (quiz module)

- Joeshua (gamification)

## Run
Entry point: `sdgapp.MainSystem`
